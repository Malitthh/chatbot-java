# Contributing

Thank you for helping. Small pull requests are the easiest to review.

1. Fork this repository and clone your fork.
2. Create a branch: `git checkout -b my-change`
3. Make your change. For a new answer or a new test, see the [README](README.md).
4. Run `.\mvnw.cmd verify` on Windows, or `./mvnw verify` on macOS and Linux. It must end with `BUILD SUCCESS`.
5. Commit with a short message that says what you did, for example `feat: answer questions about trains`.
6. Push your branch and open a pull request to `master`.

Before you write code, read the [code guide](docs/CODE-GUIDE.md). A new test must serve a risk from the [test strategy](docs/TEST-STRATEGY.md). If you add a test, change the numbers there and in the README too.

Keep the tests free of the internet, except the one with the tag `live`. Never put a key or a password in the code.
