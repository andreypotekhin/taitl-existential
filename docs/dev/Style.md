## Style Guide

### Priorities
Coding priorities:
- Convenience of human code reader
- Convenience of human end-user
- Performance where it matters

### Coding

#### Coding Style
General rules:
- Follow the surrounding project's style on coding, decomposition, documentation, etc.
- Refactor with minimal code
- Move general (non-specific to project business logic/reusable) code into separate components, 
e.g. by adding to ex.common.helper 
- Less code, less bugs

##### Naming
###### Naming - Identifiers
Avoid abbreviations in identifiers, with an exception for well-known and widely accepted
ones when used in compound identifiers, such as 'Doc' for document. 
Do not use vowel dropping, and also limit the use of numbered identifiers.
Avoid abbreviations in single-word identifiers.
In math-like contexts, e.g. around looping, use single-character identifiers for brevity.

###### Naming - Classes
Use action-oriented name (verb+noun) for logic classes focused on a single action (BuildConfigs instead of
ConfigBuilder)

###### Naming - Spank
Prefer 'spankier' names, when applicable, for variables/fields: shorter names that immediately convey purpose.  
Example: In class Tr, the field Set<Transaction> 'transactionSet' is renamed to 'already'.
Rationale: it is 'spankier' than the old one since immediately reflects the rationale, 
and does that with a single word.

###### Naming - Trivialization
For single-field (or near-single-field) classes, it is ok to use a single word trivial name
that matches class purpose. 
Ex: In classes EventKey, RuntimeKey, the essential field is named simply 'key'. 

###### Naming - Loops
Prefer single-word identifiers for the 'for' loop variables.
Prefer single-character identifiers for loop counters and other math-like variables.

###### Naming - Abbreviations
In compound identifiers, do not convert all-capital abbreviations (HTML) to camel-case (Html).

##### Comments
Javadoc comments
- Avoid HTML formatting tags in Javadocs, such as <p>, <br>, inline {@code}, but do use <pre> for multiline code
  examples.
- In user-facing code packages, use Javadoc comments with parameter, return and throws tags 
- Add Javadoc comments on non-trivival private methods
- In implementation (non end-user-facing) code packages, avoid parameter, return and throws tags
- In implementation code packages, Javadoc comments are more free-form, used to explain the rationale,
not required on class level, used mostly on essential or non-trivial methods.

We discourage non-Javadoc comments: the meaning should stem from code itself. Example: instead of creating a comment on
a method call, we can create more context by extracting the method into a well-named method or lightweight component

##### Code Formatting
Code formatting is taken care of automatic build step (with Maven plugin).
Some parts of code, such as builder chained method calls, tend to be a challenge for automatic fomatter.
We normally surround such sections with @formatter:off / @formatter:on directives.
Example: ConfigureClassRules.configure()
- Auto-formatting switch around builder section (@formatter:off / @formatter:on)
- Intelligently indent contexts, configurables and rules within chained method structure


#### OOP
##### Instantiation
- We generally prefer Builder pattern for multi-field classes or where readability is crucial  
- Objects are normally instantiated with Creator.create() - prefer that over the 'new' for extensibility
- Singletons are maintained with Creator.singleton()
- For dependency injections, one can use Creator.inject()
- Some classes (All, Exists) are instantiated with 'new' by end-user, as is part of library contract.
Since this precludes from using Creator.create(), we use a workaround: these classes delegate to
a corresponding concrete implementation (e.g. ConcreteExists), and Creator is used to instantiate/inject 
that implementation.

##### Inheritance
- Avoid deep inheritance chains
- We do not use 'final' or 'locked'  

##### Object decomposition
The goal of our way of object decomposition is to maximize 'graspability' - the ability for a reader to quickly
understand code logic.
- We divide the classes into 'public', 'orchestration' and 'logic' classes
- The 'public' classes are the end-user facing classes from our 'public' packages (com.taitl.existential)
- The 'orchestration' classes are top-level classes to which the public classes delegate. Example: ConfigBuilder 
- The 'logic' classes implement business logic. Example: BuildConfigs
- The logic classes are characterized by
  - Action-oriented name (verb+noun) (BuildConfigs instead of ConfigBuilder)
  - Focus on a single task
  - Limited or absent state: most methods can be thought of as 'static', even if they formally aren't,
  and the context is normally passed in by method parameters.
  - Belong to 'logic' packages (com.taitl.ex.logic)
  - Rich with implementation details
- The upper level 'logic' packages are thought to be similar to semi-autonomous 'apps':
  - Define own subpackage. Example: com.taitl.ex.logic.configuration, com.taitl.ex.logic.validation
  - Implement business logic as near-stateless 'actions' (.actions subpackage), mappings (.maps subpackage),
    data model (.data subpackage), business rules (.rules subpackage), outputs (.output subpackage)
  - Integrate with other 'apps' using their corresponding data model structures 

#### Testing

[Specification.md](Specification.md) indexes the authoritative topic requirements. Link their descriptive headings from
new acceptance cases. Agent sequencing is defined in [Process](auto/Process.md), not imposed on human contributors.
Record relevant measurements using the [performance guide](performance/Readme.md). Test cases for code units live in
src/test/java. Test cases backing specifications (from [Specification.md](Specification.md) ) are in
src/test/java/com/taitl/specs.

##### Testing Standards
For each implemented specification from [Specification.md](Specification.md), create a test case in the matching
subpackage of `com.taitl.specs` (`src/test/java/com/taitl/specs`).

##### Testing Guidelines
Some rules around testing we adopt:
- It is ok to test protected and private methods
- It is ok to make private methods/fields protected/default to allow testing
- As well as to make adjustments to classes to facilitate testability

##### Test Structure
Use modern test frameworks capabilities to the maximum for structuring the tests:
- Use nesting of test cases liberally
- Take advantage of the shared initialization of nested tests
- When nesting, make enclosing test class names descriptive so that child test class/method names could be shortened
- Shorten test method names by creating context with nesting, and using @DisplayName with human description.
- Use user story/specification item text as @DisplayName for nesting test case
- Use @DisplayName if test method name is a multi-word identifier
- Use test parameterization and other advanced techniques to cut down on test code size
- Prefer no empty lines/rare empty lines in test method code

##### Test coverage and isolation
- Try to achieve at least 80% line and 75% branch coverage, but do not insist on coverage of units which are in active development
- Test by coherent sets of units (e.g. class+immediate dependencies) rather than testing each class in total isolation
- The above means our unit tests are often also end-to-end tests (that's ok)
- We include all tests (including integration ones) when measuring test coverage 
- Regression tests refer to issue number in test method name and issue title in display name

##### Testing - various
- Prefer entities to primitives/stock classes when testing events/rules (e.g. OnCreate<Cat> rather than
  OnCreate<String>)

### Documenting
#### End-User documentation
The end-user documentation consists of [Readme.md](../../Readme.md),
[Troubleshooting.md](../../Troubleshooting.md), and the [docs directory](../).
It is characterized as being concise and all-encompassing, clearly conveying the meaning, 
being complete without overwhelming the reader.
Content style:
- [Readme.md](../../Readme.md) is the main entry point for end-users, more formal than other documents.
- [Troubleshooting.md](../../Troubleshooting.md) tracks common issues and remedies, prioritizing conciseness and
  clarity.
- Other documents: prioritize focus and practicality. 

#### Developer documentation
The developer documentation is in the /docs/dev/ directory.
It is characterized as being detailed and comprehensive, not shy of technical details, 
and focused on the development process and codebase.
Content style:
- Less formal compared to end-user documentation, err on the side of expressiveness and sounding less
  bureaucratic/official.

#### Documenting issues and remedies
Document issues and remedies (fixes) in [Troubleshooting.md](Troubleshooting.md) documents and deep-link to them
from error messages.
Separate end-user troubleshooting items ([Troubleshooting.md](../../Troubleshooting.md)) from development
troubleshooting
items ([Troubleshooting.md](Troubleshooting.md)).

#### Documenting the suggestions
As you assume team roles as described in 'Team roles' section below, come up with suggestions for improvements.
Add suggestion items as [action id].[action title].md file to docs/dev/suggestions/.
Suggestions are reviewed by the manager and mastermind role.
The approved suggestions get moved to docs/dev/suggestions/approved.
Implemented suggestions get moved to [docs/dev/past/suggestions](past/suggestions/).

#### Documentation formatting
Because we often read documentation as plain-text Markdown, we want it to look good in plain text editor.
In particular, we maintain line limit of 120 characters per line.

#### Action id
Include an action id for each action (suggestion, TODO item, etc.), the form of XMMDDYYNN, where X is action code
(S for suggestions, T for TODO items, M for migrations, P for planning documents), YY is year, MM is month (01-12), DD
is day (01-31), NN is
a sequence number. For instance, S07142501 is the first suggestion on July 14, 2025.
The action file (md file that conains the action) is named [action id].[action title].md
and placed to the appropriate directory (docs/dev/suggestions/, docs/dev/todo/ and the like).

#### Action format
Inside md file, place each action item (suggestion, TODO item, etc.) under a separate section (H3 heading)
with action id and title.
Inside the section, include one paragraph describing the item.
For bigger items (bigger suggestions, migrations), include a bullet list with the steps for carrying it out.
Insert a blank line between the items if multiple items share a file (rare).

#### Making suggestions
Output suggestions into the [action id].[action title].md documents in suggestions dir (docs/dev/suggestions/).
Focus each suggestion on a specific topic, so it may be implemented in parallel with other tasks.

#### TODO items
Keep track of the TODO items in [action id].[action title].md files similar to how it is done with suggestions.
TODO items have a similar directory structure to suggestions; see the [TODO directory](todo/).
Copy the [approved suggestions](suggestions/approved/) into corresponding TODO files for implementation.
Upon completion, move TODO items and corresponding suggestions to [past/todo](past/todo/) and
[past/suggestions](past/suggestions/).

### Various
- Use 'brief' notation for getters and setters (x() instead of getX())
- Prefer varargs instead of array[] method parameter, if applicable
- In non-end-user facing code, instead of 'new' keyword for bigger components, we often prefer use
  Creator.create()/Creator.singleton() to facilitate extensibility.

### What to avoid
Being a principled team, we fight a few dogmas.

We avoid, unless there is a valid reason: - non-wildcard imports - 'final' keyword - 'private' access modifier
(prefer default or protected) - reference syntax (method references) in lambdas - Optionals - @Override annotation - reflection - overuse of
streams - Camel-case abbreviations (e.g. HTML -> Html) - HTML formatting tags in Javadocs, such as <p> and <br> -
non-Javadoc comments (the meaning should stem from code) - testing a class in total isolation (we test coherent clusters
of classes instead of mocking around)
