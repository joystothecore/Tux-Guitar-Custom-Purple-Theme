#define UNICODE
#define _UNICODE
#define WIN32_LEAN_AND_MEAN

#include <windows.h>
#include <shellapi.h>
#include <wchar.h>
#include <stdlib.h>

static void ensure_dir(const wchar_t *path) {
    CreateDirectoryW(path, NULL);
}

static size_t append_str(wchar_t *dst, size_t cap, size_t len, const wchar_t *src) {
    while (*src && len + 1 < cap) {
        dst[len++] = *src++;
    }
    dst[len] = L'\0';
    return len;
}

/* Windows CommandLineToArgvW-compatible quoting for arbitrary UTF-16 arguments
   (handles Korean, spaces, parentheses, ampersands, brackets, quotes, backslashes). */
static size_t append_quoted_arg(wchar_t *dst, size_t cap, size_t len, const wchar_t *arg) {
    len = append_str(dst, cap, len, L"\"");
    const wchar_t *p = arg;
    while (*p) {
        size_t backslashes = 0;
        while (*p == L'\\') {
            backslashes++;
            p++;
        }
        if (*p == L'\0') {
            for (size_t i = 0; i < backslashes * 2; i++) {
                len = append_str(dst, cap, len, L"\\");
            }
            break;
        } else if (*p == L'"') {
            for (size_t i = 0; i < backslashes * 2 + 1; i++) {
                len = append_str(dst, cap, len, L"\\");
            }
            len = append_str(dst, cap, len, L"\"");
            p++;
        } else {
            for (size_t i = 0; i < backslashes; i++) {
                len = append_str(dst, cap, len, L"\\");
            }
            if (len + 1 < cap) {
                dst[len++] = *p;
                dst[len] = L'\0';
            }
            p++;
        }
    }
    len = append_str(dst, cap, len, L"\"");
    return len;
}

int WINAPI wWinMain(HINSTANCE hInstance, HINSTANCE hPrevInstance, PWSTR lpCmdLine, int nCmdShow) {
    (void)hInstance;
    (void)hPrevInstance;
    (void)lpCmdLine;
    (void)nCmdShow;

    wchar_t exePath[MAX_PATH * 4];
    DWORD pathLen = GetModuleFileNameW(NULL, exePath, (DWORD)(sizeof(exePath) / sizeof(exePath[0])));
    if (pathLen == 0 || pathLen >= sizeof(exePath) / sizeof(exePath[0])) {
        MessageBoxW(NULL, L"실행 경로를 확인할 수 없습니다.", L"TuxGuitar Purple Edition", MB_OK | MB_ICONERROR);
        return 1;
    }

    wchar_t *lastSlash = wcsrchr(exePath, L'\\');
    if (lastSlash) {
        *lastSlash = L'\0';
    }

    wchar_t javaExe[MAX_PATH * 4];
    wchar_t tgJar[MAX_PATH * 4];
    wchar_t profileDir[MAX_PATH * 4];
    wchar_t cfgDir[MAX_PATH * 4];
    wchar_t shareDir[MAX_PATH * 4];
    wchar_t tmpDir[MAX_PATH * 4];
    wchar_t homeDir[MAX_PATH * 4];

    swprintf(javaExe, MAX_PATH * 4, L"%ls\\jre\\bin\\javaw.exe", exePath);
    swprintf(tgJar, MAX_PATH * 4, L"%ls\\lib\\tuxguitar.jar", exePath);

    if (GetFileAttributesW(javaExe) == INVALID_FILE_ATTRIBUTES) {
        MessageBoxW(NULL, L"내장 Java 런타임(jre\\bin\\javaw.exe)을 찾을 수 없습니다.", L"TuxGuitar Purple Edition", MB_OK | MB_ICONERROR);
        return 1;
    }
    if (GetFileAttributesW(tgJar) == INVALID_FILE_ATTRIBUTES) {
        MessageBoxW(NULL, L"TuxGuitar 라이브러리(lib\\tuxguitar.jar)를 찾을 수 없습니다.", L"TuxGuitar Purple Edition", MB_OK | MB_ICONERROR);
        return 1;
    }

    swprintf(profileDir, MAX_PATH * 4, L"%ls\\profile", exePath);
    swprintf(cfgDir, MAX_PATH * 4, L"%ls\\config", profileDir);
    swprintf(shareDir, MAX_PATH * 4, L"%ls\\user-share", profileDir);
    swprintf(tmpDir, MAX_PATH * 4, L"%ls\\tmp", profileDir);
    swprintf(homeDir, MAX_PATH * 4, L"%ls\\home", profileDir);

    ensure_dir(profileDir);
    ensure_dir(cfgDir);
    ensure_dir(shareDir);
    ensure_dir(tmpDir);
    ensure_dir(homeDir);

    const size_t cmdCap = 32768;
    wchar_t *cmd = (wchar_t *)calloc(cmdCap, sizeof(wchar_t));
    if (!cmd) {
        return 1;
    }

    size_t len = 0;
    len = append_quoted_arg(cmd, cmdCap, len, javaExe);
    len = append_str(cmd, cmdCap, len, L" --enable-native-access=ALL-UNNAMED");
    len = append_str(cmd, cmdCap, len, L" -cp \"lib\\*;share;dist\"");
    len = append_str(cmd, cmdCap, len, L" -Dtuxguitar.home.path=.");
    len = append_str(cmd, cmdCap, len, L" -Dtuxguitar.share.path=share");
    len = append_str(cmd, cmdCap, len, L" -Djava.library.path=lib");

    wchar_t propBuf[MAX_PATH * 4 + 64];
    swprintf(propBuf, MAX_PATH * 4 + 64, L"-Dtuxguitar.config.path=%ls", cfgDir);
    len = append_str(cmd, cmdCap, len, L" ");
    len = append_quoted_arg(cmd, cmdCap, len, propBuf);

    swprintf(propBuf, MAX_PATH * 4 + 64, L"-Dtuxguitar.user-share.path=%ls", shareDir);
    len = append_str(cmd, cmdCap, len, L" ");
    len = append_quoted_arg(cmd, cmdCap, len, propBuf);

    swprintf(propBuf, MAX_PATH * 4 + 64, L"-Djava.io.tmpdir=%ls", tmpDir);
    len = append_str(cmd, cmdCap, len, L" ");
    len = append_quoted_arg(cmd, cmdCap, len, propBuf);

    swprintf(propBuf, MAX_PATH * 4 + 64, L"-Duser.home=%ls", homeDir);
    len = append_str(cmd, cmdCap, len, L" ");
    len = append_quoted_arg(cmd, cmdCap, len, propBuf);

    len = append_str(cmd, cmdCap, len, L" app.tuxguitar.app.TGMainSingleton");

    int argc = 0;
    LPWSTR *argv = CommandLineToArgvW(GetCommandLineW(), &argc);
    if (argv != NULL) {
        for (int i = 1; i < argc; i++) {
            len = append_str(cmd, cmdCap, len, L" ");
            len = append_quoted_arg(cmd, cmdCap, len, argv[i]);
        }
        LocalFree(argv);
    }

    STARTUPINFOW si;
    PROCESS_INFORMATION pi;
    ZeroMemory(&si, sizeof(si));
    ZeroMemory(&pi, sizeof(pi));
    si.cb = sizeof(si);

    BOOL ok = CreateProcessW(
        javaExe,
        cmd,
        NULL,
        NULL,
        FALSE,
        CREATE_NO_WINDOW,
        NULL,
        exePath,
        &si,
        &pi
    );

    free(cmd);

    if (!ok) {
        MessageBoxW(NULL, L"TuxGuitar Purple Edition을 시작하지 못했습니다.", L"TuxGuitar Purple Edition", MB_OK | MB_ICONERROR);
        return 1;
    }

    CloseHandle(pi.hThread);
    CloseHandle(pi.hProcess);
    return 0;
}
