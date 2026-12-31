# Test strategy

## Who uses the bot

- **A traveller** asks in their own words, makes typing mistakes, and wants a right answer or an honest "I don't know".
- **The owner of the bot** adds answers to a text file and wants to know what people ask.
- **A developer** wants to change the bot without breaking it.

## Risks

We test what would hurt these people. Every test names its risk as a JUnit tag, so `-Dgroups=R4-offline` runs the tests of one risk.

| Risk | What could go wrong | How bad | Test class | Tests |
| --- | --- | --- | --- | --- |
| R1-answers | A known question isn't found, or gets the answer to another one | High: a wrong answer is worse than none | `AnswerBookTest` | 12 |
| R2-chat | Something that a person types ends the chat | High: the person is gone | `ConversationTest` | 11 |
| R3-weather | The weather is wrong, or from the wrong place | Medium: a bad plan for the day | `WeatherTest`, `OpenMeteoClientTest`, `ConversationTest` | 7 |
| R4-offline | The service is down, slow or sends nonsense, and the bot hangs or stops | High: it will happen one day | `OpenMeteoClientTest`, `ConversationTest` | 9 |
| R5-learning | A question that the bot couldn't answer gets lost | Medium: the bot never gets better | `UnknownQuestionsTest`, `ConversationTest` | 4 |
| R6-content | Somebody makes a mistake in `questions.txt` | Medium: an answer is missing and nobody notices | `QuestionFileTest` | 7 |

The total is 50. A row of a data table counts as one test.

## Techniques, with an example from this repo

- **Equivalence classes.** `AnswerBookTest` has three groups of questions: the same words, nearly the same words, and another topic. Each group has its own expected result.
- **Negative tests.** `AnswerBookTest.doesNotGuess` asks for the capital of Sri Lanka while the bot knows only the capital of France. The likely mistake is to answer Paris.
- **Boundaries.** `ConversationTest.survivesALineWithoutAQuestion` types the smallest lines there are: nothing, spaces, one question mark.
- **Error guessing.** `OpenMeteoClientTest.reportsAWrongAnswer` lists what a web service sends on a bad day: an error, an empty answer, half an answer, a web page.
- **State.** `UnknownQuestionsTest.addsToTheEnd` makes a second object for the same file, as after a restart.
- **Check the real content.** `QuestionFileTest.realFileIsComplete` asks every question in the file that we ship.

## Test levels

| Level | What is real | Example |
| --- | --- | --- |
| Unit | One class | `WeatherTest` |
| Integration | The client and real HTTP, with a small server on your computer | `OpenMeteoClientTest` |
| Whole conversation | Everything except the weather | `ConversationTest` |
| Live | The real Open-Meteo service | `OpenMeteoLiveTest` |

The first three need no network and run in a few seconds, so they run on every change. The live test is left out of the normal run. If it were part of it, a problem at Open-Meteo would stop our work. Run it before a release, or when the weather looks strange.

## What we don't test, and why

- **The facts in the answers:** a test can't know if a train still runs. A person must read them.
- **`App`:** it only connects the parts. Starting the bot by hand shows if it works.
- **Many users at once:** it is a console program for one person.
- **Other languages:** the bot speaks only English.

## Known limits

These are choices, not faults.

- The bot compares words. It doesn't understand them. "Where can I pay with dollars?" finds nothing, although the answer about the rupee would help.
- The weather is always for Colombo, and the reply says so.

## When are we done

A change can be merged when `mvnw verify` passes: no failed test and no code rule broken. The same command runs on GitHub for each pull request.
