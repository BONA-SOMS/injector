# BONA Injector

BONA Injector is an Android mobile coding workspace with a draggable floating overlay and a locally embedded Lua runtime.

## Working features
- **Lua execution:** runs Lua scripts locally using LuaJ 3.0.1.
- **Output console:** captures Lua `print(...)` output and displays runtime errors.
- **Local save:** saves the current Lua source on the device.
- **Floating overlay:** Android system overlay permission enables a movable BONA bubble over other apps.

## Language support status
| Language | Current status |
|---|---|
| Lua | Executable locally with LuaJ |
| Luau | Editor only; LuaJ is not a Luau runtime |
| C / C++ | Editor only; native compiler not bundled |
| C# / CS | Editor only; .NET runtime not bundled |
| Java | Editor only; Android does not expose a general-purpose Java compiler |
| Python | Editor only; Python runtime not bundled |

The app reports editor-only languages as not executed. It does not pretend they ran.

## Security and scope
This is a standalone development workspace, **not an injector for third-party apps or games**. It does not attach to other processes, modify game memory, bypass protections, or execute code inside another app. The embedded Lua environment removes common file, operating-system, package, debug, and Java-bridge globals. This is a lightweight local scripting environment, not a hardened hostile-code sandbox; only run scripts you trust.

## Build
GitHub Actions builds a debug APK on pushes and manual workflow runs. Download the `BONA-Injector-debug-apk` artifact from a successful run.
