# Code guide

How the code in this repo is written, and why. The examples called "weak" come from the first version of this project, which had one class.

## Principles, and where to see them

| Principle | In one sentence | See it in |
| --- | --- | --- |
| Single responsibility | A class has one reason to change. New answers change `questions.txt`, a new weather service changes one class. | `Chatbot`, `OpenMeteoClient` |
| Depend on an interface | The bot knows that somebody can tell the weather. It doesn't know who. | `WeatherClient` |
| Pass things in | The keyboard, the screen, the chance and the web address come from outside. So a test can replace each of them. | `App`, `Conversation` |
| Small interfaces | `WeatherClient` has one method, so a test needs one line to play the weather. | `WeatherClient` |
| Keep data out of the code | The owner can add an answer without knowing Java. | `questions.txt` |
| Data doesn't change | Records can't be changed after they are made. | `Question`, `Topic`, `Weather` |
| Fail fast and say why | A mistake in the file stops the bot at the start, with the number of the line. | `QuestionFile` |
| Expect the network to fail | "No weather" is a normal result with its own reply. | `WeatherUnavailableException` |
| Don't repeat yourself | One method makes a question comparable, for typed lines and for the file. | `Question.of` |
| Keep it simple | Comparing words is enough for ten topics. | `AnswerBook` |
| Build only what you need | One city, one file, one language. | everywhere |

## Weak code made better

### 1. No key in the code

Weak, with the key left out here:

```java
URL url = new URL("https://api.openweathermap.org/data/2.5/weather?q=Colombo&appid=...");
```

Everybody who can read the repo can use the key, and Git keeps it even after it is deleted from the file. The only cure is to make the key invalid.

Better, from `OpenMeteoClient`:

```java
public OpenMeteoClient(HttpClient http, URI server, Duration patience) {
```

This service needs no key at all. If yours does, read it from an environment variable.

### 2. Think of the smallest input

Weak:

```java
String command = sc.nextLine();
if (command.charAt(command.length()-1)=='!' ||
```

An empty line has length 0, so this asks for the letter at place -1. Pressing Enter ended the program.

Better, from `Chatbot`:

```java
Question question = Question.of(line);
if (question.isEmpty()) {
    return Reply.of(EMPTY_LINE);
}
```

### 3. Compare like with like

Weak:

```java
{"What is the climate like in Sri Lanka?","Climates"},
...
if (inArray(command.toLowerCase(), chatBot[j*2])) {
```

The typed line is in small letters, the list has capitals. They are never equal, so the bot could not answer its own questions. No test noticed, because there was none.

Better, from `AnswerBook`:

```java
topics.forEach(topic -> topic.questions().forEach(question -> topicOf.put(Question.of(question), topic)));
```

Both sides go through `Question.of`.

### 4. An error is not an empty text

Weak:

```java
} catch (Exception e) {
    e.printStackTrace();
}
return data;
```

Without a network, a person saw a page of Java errors and then "today's weather is", followed by nothing.

Better, from `Chatbot`:

```java
} catch (WeatherUnavailableException e) {
    return NO_WEATHER;
}
```

### 5. Deciding is not printing

Weak:

```java
if (command.equalsIgnoreCase("exit")) {
    reply = reply + " Will see you soon!";
    System.out.println(reply);
    System.exit(0);
}
```

`System.exit` stops everything, also the test that wants to check it.

Better, from `Chatbot`:

```java
if (EXIT_WORDS.contains(question.text())) {
    return new Reply(GOODBYE, true);
}
```

`Chatbot` decides and `Conversation` prints. A test looks at the result.

### 6. Add to a file, don't rewrite it

Weak:

```java
while (scanFile.hasNextLine())
    questions = questions.trim() + "\n" + scanFile.nextLine();
...
FileWriter fileWrite = new FileWriter("customer.txt");
```

To add one line, this reads the whole file and writes it again. If the program stops in between, all old questions are gone. And if the file isn't there yet, it fails.

Better, from `UnknownQuestions`:

```java
Files.write(file, List.of(question.text()), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
```

## Comments

Good names come first. A comment is for what the code can't say: a reason, a trap, or a strange answer of a service.

- A comment has at most 2 lines of 120 characters. The header above a class may have 5.
- It says why, not what.
- No history, no names, no dates, no code in comments, no notes for later.

Weak: `// check if connected or not`. The code already says so.

Better, from `Conversation`: `// No line means that the input was closed, with Ctrl+D or Ctrl+Z. That is a way to leave, not an error.` Without this comment, somebody would wonder how a line can be missing.

## Rules that the build checks

Run all of them with `.\mvnw.cmd verify`, or without the tests: `.\mvnw.cmd verify -DskipTests`. A broken rule stops the build.

| Rule | Checked by |
| --- | --- |
| The format of the code. Fix it with `.\mvnw.cmd spotless:apply` | Spotless |
| No line above 120 characters | Checkstyle |
| Comments: at most 2 lines, headers 5, no code in comments, no notes for later | Checkstyle |
| No `Thread.sleep`, no `printStackTrace`, no empty or too general `catch` | Checkstyle |
| Methods up to 30 lines, 5 parameters and 8 paths | Checkstyle |
| No unused imports or variables, no numbers without a name in the main code | Checkstyle |
| No compiler warnings | the compiler, with `-Xlint:all` |

The rules are in [`config/checkstyle.xml`](../config/checkstyle.xml). Try it: write a comment with three lines and run the check.
