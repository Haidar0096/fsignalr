# Releasing fsignalr

For the maintainer who publishes this package. This file is public.

A release is a new version on [pub.dev](https://pub.dev/packages/fsignalr), published by hand. A
published version cannot be deleted, so nothing is published without the repository owner's go.
In the commands, `X.Y.Z` is the new version, `my-branch` your branch and `COMMIT` the id noted in step 5.
The Flutter version is in `.fvmrc` and is used through [fvm](https://fvm.app); `fvm install` installs it.

## 1. Pick the version number

Use [semantic versioning](https://semver.org), counting from the newest version on pub.dev. If in
doubt, see [the Dart version rules](https://dart.dev/tools/pub/semver-rules).

- Patch (`1.3.0` to `1.3.1`): fixes only; what `lib/fsignalr.dart` exports, the public Dart interface,
  stays the same.
- Minor (`1.3.0` to `1.4.0`): something is added, and existing apps keep working unchanged.
- Major (`1.3.0` to `2.0.0`): an existing app may have to change its code.

## 2. Branch from `main` and make the change

1. Run `git fetch origin`, then `git switch --no-track -c my-branch origin/main`. Change the code.
2. Set `version: X.Y.Z` in `pubspec.yaml`.
3. Add a `## X.Y.Z` section at the end of `CHANGELOG.md`, saying what changes for apps that use the
   package. Update `README.md` if the usage or the limitations changed.
4. Run `(cd example && fvm flutter pub get)`, which writes the new version into `example/pubspec.lock`.
   After a change of the Flutter version it can change more in the example; that belongs to the change.

## 3. Review the code and test it

1. The owner reads the whole change. Then commit it and run `git push -u origin my-branch`.
2. Run `fvm dart pub publish --dry-run`, which uploads nothing. Fix every warning.
3. The test uses the files in your folder, so they must be exactly what is on GitHub. With `my-branch`
   checked out, `git status --short` and `git diff origin/my-branch my-branch` must both print nothing.
4. Test on an Android emulator, with a small Flutter app that talks to a small .NET SignalR server;
   neither is in this repository. Run the same checks twice, changing only the dependency in the app's
   `pubspec.yaml` and running `fvm flutter pub get` after each change:
   - old: the version now on pub.dev, by its exact number, for example `fsignalr: 1.3.0`
   - new: your branch, as `fsignalr:` with `path: <path to your checkout>` below it
5. Test everything the change touched, and always connecting, calling a server method, receiving
   messages, losing the server, stopping, starting again and disposing. Anything worse than before stops
   the release. If anything changes after the test, in the pull request too, do all of step 3 again.

## 4. Open a pull request and review it

Run `gh pr create --base main --title "Release X.Y.Z" --body "What changed and how it was tested"`. The
owner reviews every pull request before it is merged, the owner's own included.

## 5. Squash merge it into `main`

If another change was merged after you tested, `main` now holds two changes that nobody tested together.
So compare `main` with what you tested, right after the merge:

```sh
gh pr merge my-branch --squash
git fetch origin
git rev-parse origin/main
git diff my-branch COMMIT
```

The third command prints the id of the newest commit on `main`: note it, it is `COMMIT` from here on. The
last one must print nothing. If it prints something, stop and find out why:

- `gh pr view my-branch` must show the pull request as merged. If not, merge it and compare again.
- If your branch has commits that `main` lacks, start again at step 2 with a new branch for them.
- If `main` holds another change too, run `git switch main`, `git pull --ff-only` and
  `git rev-parse main`; that id is now `COMMIT`. If the version number and the changelog fit both
  changes, do items 2 to 5 of step 3 with `main` in place of `my-branch`, then go on to step 6. To
  correct something, start again at step 2 with a new branch.

## 6. Publish exactly that commit

`main` can move again, and pub also packs files that are not in git. So publish `COMMIT` itself, from a
fresh clone in a folder outside your checkout:

```sh
git clone https://github.com/Haidar0096/fsignalr.git fsignalr-X.Y.Z
cd fsignalr-X.Y.Z
git switch --detach COMMIT
fvm dart pub publish --dry-run
git rev-parse HEAD
git status --short
```

The dry run must name version `X.Y.Z`, list only files that belong in the package and show no warnings.
If not, nothing is published and `X.Y.Z` is still free: delete the clone and start again at step 2 with a
new branch and the same number. The last two commands must print `COMMIT` and nothing; if not, clone again.

If all is well and the owner gives the go, run `fvm dart pub publish` there, with an account that may
upload this package (`fvm dart pub login` signs you in). Never use `--force` or `--skip-validation`. Then
look for `X.Y.Z` on the [versions page](https://pub.dev/packages/fsignalr/versions), also if the command
failed or was stopped; it can take a few minutes. Only if it is still not there, repeat the last three
commands above and publish again. Go on to step 7 only when it is there.

## 7. Tag that commit

The tag means: this commit is the code that is on pub.dev. Never tag what was not published. In that clone:

```sh
git tag -a vX.Y.Z -m "fsignalr X.Y.Z, as published on pub.dev" COMMIT
git show vX.Y.Z:pubspec.yaml | grep '^version:'
git push origin vX.Y.Z
```

Push the tag only if the second command prints the new version. If it does not, delete the unpushed tag
with `git tag -d vX.Y.Z` and find out why. A pushed tag is never moved or deleted.
Last, set `fsignalr: X.Y.Z` in the test app, run `fvm flutter pub get`, connect once, delete the clone.

## If a release is bad

The tag stays, because that commit is still what was published.

- **Publish a fix**, the normal way: the next patch version, through all the steps above.
- **Retract the bad version** as well if new users must not get it: on the package's Admin tab on
  pub.dev, within seven days of publishing. It can be restored within seven days of retracting. The
  version stays listed as retracted, and an app with it in its `pubspec.lock` can keep using it.
