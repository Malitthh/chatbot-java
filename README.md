# Travel Bot

A small chatbot for the console that answers travel questions about Sri Lanka, and tells the weather in Colombo. A bot that gives a wrong answer, or stops in the middle of a chat, sends people away. So this project is also about testing: every part can be checked without a keyboard and without the internet.

You will practise splitting a program into small parts, passing in what a class needs, tests with a made-up service, clear behaviour when the network is gone, and code rules that a tool checks.

## A chat

```
Welcome to Travel Bot. Type help to see what I know, or exit to leave.
Human: hello
Robot: Ayubowan!
Human: which currency do they use in Sri Lanka?
Robot: The Sri Lankan rupee (LKR).
Human: how is the weather
Robot: In Colombo it is 31 degrees with a cloudy sky.
Human: is there a night train to Ella?
Robot: I don't know that yet. I wrote your question down, so that somebody can add the answer.
Human: bye
Robot: See you soon!
```

## What you need

| Tool | Check it with |
| --- | --- |
| [Java JDK 17 or newer](https://adoptium.net) | `java -version` |
| [Git](https://git-scm.com/downloads) | `git --version` |

You don't need to install Maven, because the Maven wrapper in this project downloads it. You don't need a key for the weather either: [Open-Meteo](https://open-meteo.com) is free for non-commercial use.

## Quick start

Windows PowerShell:

```powershell
git clone https://github.com/Malitthh/chatbot-java.git
cd chatbot-java
.\mvnw.cmd -q compile exec:java
```

macOS, Linux or Git Bash:

```bash
git clone https://github.com/Malitthh/chatbot-java.git
cd chatbot-java
./mvnw -q compile exec:java
```

The first start takes a minute or two because it downloads the libraries. With a new Java version you may see some lines that start with `WARNING`. They come from Maven, not from the bot.

Run the tests:

```powershell
.\mvnw.cmd verify
```

You should see:

```
Tests run: 50, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## Walk the product first

Do this by hand once. Then you know what the tests do, and why.

1. Start the bot and type `help`.
2. Ask `What currency is used in Sri Lanka?`, then the same in capitals, then in your own words.
3. Ask `What is the capital of Sri Lanka?`. The bot knows the capital of France. Why is it good that it doesn't answer Paris?
4. Press Enter without typing anything. The first version of this bot crashed here.
5. Type `weather`. Then turn off your network and type it again.
6. Ask something that the bot can't know, then `exit`. Open the new file `unknown-questions.txt`.

## Teach the bot something

Open [`questions.txt`](src/main/resources/questions.txt) and add a line with an answer to the question from step 6:

```
Is there a night train to Ella? ; night train | Please ask at the railway station, because the timetable changes.
```

Answer only what you are sure of. Then start the bot again and ask. If the line has a mistake, the bot tells you its number.

## How it is laid out

```
src/main/java/bot/chatbot/
  App             puts the parts together and starts the chat
  Conversation    reads a line and prints the reply, until somebody leaves
  Chatbot         decides what to reply
  answers/        Question, AnswerBook (finds the answer), QuestionFile (reads questions.txt),
                  UnknownQuestions (writes down what the bot didn't know)
  weather/        WeatherClient (the interface), OpenMeteoClient (the real service), Weather
src/main/resources/questions.txt     what the bot knows
src/test/java/bot/chatbot/           the tests, in the same folders as the code
config/checkstyle.xml                the code rules
docs/                                the test strategy and the code guide
```

`Chatbot` never touches the keyboard, the screen or the internet. That is why a test can hold a whole conversation in a few milliseconds.

## Daily commands

On macOS and Linux, use `./mvnw` in place of `.\mvnw.cmd`.

| I want to | Command |
| --- | --- |
| Chat | `.\mvnw.cmd -q compile exec:java` |
| Run everything that GitHub runs | `.\mvnw.cmd verify` |
| Run only the tests | `.\mvnw.cmd test` |
| Run the tests of one risk | `.\mvnw.cmd test "-Dgroups=R4-offline"` |
| Run one class | `.\mvnw.cmd test "-Dtest=AnswerBookTest"` |
| Run one test | `.\mvnw.cmd test "-Dtest=ConversationTest#holdsAConversation"` |
| Check the real weather service | `.\mvnw.cmd test "-Dgroups=live" "-DexcludedGroups="` |
| Check only the code rules | `.\mvnw.cmd verify -DskipTests` |
| Fix the formatting | `.\mvnw.cmd spotless:apply` |

## Write your first test

The bot doesn't know an answer. Does the chat go on after that? Add this test to [`ConversationTest.java`](src/test/java/bot/chatbot/ConversationTest.java), above the last `}`:

```java
    @Test
    @Tag(Risk.CHAT)
    @DisplayName("The chat goes on after an unknown question")
    void goesOnAfterAnUnknownQuestion() throws IOException {
        var screen = chat(RAINY, "Is there a night train?", "what is the capital of france");

        assertThat(screen).contains("Human: Robot: Paris.");
    }
```

`RAINY` is a made-up weather. `chat` types the lines and gives back the screen. Run it:

```powershell
.\mvnw.cmd test "-Dtest=ConversationTest#goesOnAfterAnUnknownQuestion"
```

Now make it fail on purpose: change `Paris` to `London` and run it again. A test that you never saw fail proves nothing. Then change it back, and run `.\mvnw.cmd verify`.

## Learning path

From easy to hard.

1. **Two new topics.** Add two questions that a visitor would ask. *Good looks like:* you checked the facts, and `verify` passes without a change in the code.
2. **A question that finds the wrong answer.** Read `AnswerBook`, then find a question that gets a wrong answer. *Good looks like:* a new row in `doesNotGuess` that is red first. Then a fix that keeps all the other rows green.
3. **Rain or no rain.** Let the bot say "Take an umbrella" when it rains. *Good looks like:* the test comes first, and only `Weather` changes.
4. **Weather in Kandy.** Let people ask for a second city. *Good looks like:* the city is a small data type and not a copy of `OpenMeteoClient`. A city that the bot doesn't know gets a clear reply.
5. **Remember the weather.** Ask the service at most once in ten minutes. *Good looks like:* a new class that implements `WeatherClient` and wraps the old one. The time comes in through a `java.time.Clock`, so no test waits.
6. **Another way to chat.** Put the bot behind a small web page. *Good looks like:* `Chatbot` and everything below it stays as it is.

## If something goes wrong

- **`java` is not found or `JAVA_HOME` is not set:** install the JDK, then open a new terminal.
- **`release version 17 not supported`:** your Java is older than 17. Check `java -version`.
- **`questions.txt, line 12: ...`:** that line has a mistake. The message says which one.
- **`I can't reach the weather service right now`:** check your network, then run the live test from the table above.
- **`format violations`:** run `.\mvnw.cmd spotless:apply`.

`unknown-questions.txt` keeps what people type, and it stays on your computer. Git ignores it. Don't type anything private.

## Read more

- [Test strategy](docs/TEST-STRATEGY.md): the risks, the techniques and what isn't tested
- [Code guide](docs/CODE-GUIDE.md): the principles, the rules, and weak code made better
- [Open-Meteo documentation](https://open-meteo.com/en/docs), [Java HttpClient](https://docs.oracle.com/en/java/javase/17/docs/api/java.net.http/java/net/http/HttpClient.html)
- [JUnit](https://docs.junit.org/current/), [AssertJ](https://assertj.github.io/doc/), [Checkstyle](https://checkstyle.org) and [Spotless](https://github.com/diffplug/spotless/tree/main/plugin-maven)

## Contributing

Pull requests are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) first. For a question or a problem, open an [issue](https://github.com/Malitthh/chatbot-java/issues).
