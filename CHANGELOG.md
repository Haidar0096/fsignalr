## 1.0.0

* Initial Release

## 1.1.0

* Fixed some todos
* Upgraded android gradle plugin version to 8.4.0

## 1.2.0

* Added new methods to the api to retrieve the connection id and connection state.
* The `startConnection` method now returns the connection id.

## 1.3.0

* Updated dependencies
* Clear resources in onDetachedFromEngine method

## 1.3.1

* Updated the SignalR client for Java from 8.0.4 to 10.0.16. If the connection dropped while connecting, the old client could wait forever, and if it was stopped or disposed while connecting, it could crash the app; the new one returns an error or stops normally. The update also replaces an okio version with a known vulnerability (CVE-2023-3635).
* Fixed a crash when the server sends a null argument. The null now arrives as a null element of `args` in `onMessageReceivedCallback`.
* `init` now throws when it fails. This includes platforms other than Android, where it always fails because the plugin only supports Android. Before, it returned normally and the next calls on the manager failed.
* `onConnectionClosedCallback` now receives the error message of the closed connection when there is one. When there is none, as on a normal stop and on some lost connections, it still receives "Unknown exception".
* Fixed connections being lost in apps with more than one Flutter engine, when one of the engines closes.
* Fixed a possible crash when the app closes while a connection is being disposed.
