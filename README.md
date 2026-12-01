# OpenJML27

OpenJML ported to **Java 27**: the [OpenJML](https://github.com/OpenJML/OpenJML) tool for the Java Modeling
Language (JML), rebuilt on the OpenJDK **jdk-27-ga** compiler instead of jdk-21-ga.

OpenJML checks Java programs against their JML specifications. It type-checks the specifications (`--check`),
proves them with an SMT solver (`--esc`, extended static checking), and compiles them into runtime checks
(`--rac`, runtime assertion checking). Because OpenJML is a modified `javac`, each OpenJML build is tied to one
Java version. This port lets you check and run code that uses Java 22–27 language features (flexible constructor
bodies, `import module`, Markdown `///` doc comments, unnamed variables and patterns, and others).

This port is based on OpenJML **21.0.29** (upstream `master-21`). It is not an official OpenJML release; the upstream
project, documentation and issue tracker are at [github.com/OpenJML/OpenJML](https://github.com/OpenJML/OpenJML)
and [openjml.org](https://www.openjml.org).

## Download and install

Download the zip for your platform from the [Releases](../../releases) page:

| Platform | File |
|---|---|
| Linux x86_64 | `openjml-ubuntu-24.04-<version>.zip` |
| Linux arm64 | `openjml-ubuntu-24.04-arm64-<version>.zip` |
| Windows x86_64 | `openjml-windows-<version>.zip` |
| macOS Apple silicon | `openjml-macos-arm64-<version>.zip` |
| macOS Intel | `openjml-macos-x86_64-<version>.zip` |

Each zip is self-contained: a Java 27 JDK with OpenJML built in, the JML specifications of the Java library,
SMT solvers (Z3, cvc5 and others), launcher scripts, the tutorial examples, the language server and a VS Code
extension. `jmlruntime.jar`, the runtime library for RAC-compiled programs, is also attached to each release on its own.

Unzip into an empty folder and run the `openjml` script in it (`openjml.bat` on Windows). On macOS, run
`./mac-setup` once so that Gatekeeper lets the bundled JDK and solvers run.

```bash
unzip openjml-macos-arm64-27.0.29.zip -d openjml
cd openjml
./mac-setup              # macOS only
./openjml --version
```

## Usage

The command line is the same as upstream OpenJML (see the [OpenJML User Guide](https://www.openjml.org/documentation/)):

```bash
./openjml --check MyClass.java          # type-check Java and JML
./openjml --esc MyClass.java            # prove the specifications with an SMT solver
./openjml --rac MyClass.java            # compile with runtime assertion checks
./openjml-java -cp . MyClass            # run a RAC-compiled program
```

Example (`Max.java`):

```java
public class Max {
    //@ requires a != null && a.length > 0;
    //@ ensures (\forall int i; 0 <= i && i < a.length; \result >= a[i]);
    public static int max(int[] a) {
        int m = a[0];
        //@ maintaining 1 <= k && k <= a.length;
        //@ maintaining (\forall int i; 0 <= i && i < k; m >= a[i]);
        //@ decreases a.length - k;
        for (int k = 1; k < a.length; k++) if (a[k] > m) m = a[k];
        return m;
    }
}
```

`./openjml --esc Max.java` proves `max` correct.

## What changed for Java 27

JDK 22 to 27 changed many of the javac internals that OpenJML extends. The main adaptations:

- **End positions** are stored in the syntax trees (JDK 27 removed `EndPosTable`). OpenJML's trees, ESC traces and
  the language server use the new representation, and diagnostics now carry real end positions.
- **Lint and `@SuppressWarnings`** are mapped by source position (JDK 27's `LintMapper`). OpenJML maps its
  specification files, nested classes and the JML specification written before a method, so suppressions in
  `.jml` files work as before.
- **New language features work with JML**: `import module` declarations, compact source files (a top-level
  `void main()` with JML statements in it), flexible constructor bodies (statements before `super(...)`), unnamed
  variables and Markdown `///` comments are type-checked and verified. A constructor's JML specification is not
  checked as if it were in the constructor prologue, and javac's new constructor checks accept JML expressions.
  One limitation: `--rac` does not insert runtime checks into a constructor that has statements before its
  `this(...)`/`super(...)` call (it says so with a warning); `--check` and `--esc` handle such constructors fully.
- `var` is a tree node (`JCVarType`), `///` starts a Markdown doc comment, String Templates and `TypeTag.UNKNOWN`
  are gone, and many javac APIs changed (`Annotate`, `Check`, `Resolve`, `ParserFactory`, `JavacParser`, `Log`, ...).
- **Library specifications** (branch [`specs`](../../tree/specs)) follow the JDK 27 library: new `final` classes,
  removed `Thread` methods, the `AsymmetricKey` interface, changed `LocalDate` fields, and others. A specification
  need not name a preview-API supertype (such as the PEM API's `BinaryEncodable`).

## Repository layout

| Branch | Contents |
|---|---|
| `main` | OpenJML on JDK 27: upstream `master-21` merged with `vendor-27-ga`, plus the port |
| `vendor-27-ga` | Verbatim OpenJDK `jdk-27-ga` sources: the vendor branch the port merges from |
| `specs` | The JML specifications of the Java library, adapted to JDK 27 (from upstream `Specs`, `master-21`) |

The source tree is upstream's: `OpenJMLsrc` is the modified OpenJDK (OpenJML's own code is under
`src/jdk.compiler/share/classes/org/jmlspecs`), `OpenJMLTest` holds the test suites, `OpenJMLlsp` the language
server and VS Code extension. [CLAUDE.md](CLAUDE.md) gives a developer overview.

## Building from source

Clone this repository and its siblings into one folder; the `specs` branch of this repository goes in `Specs`:

```bash
mkdir OpenJML27 && cd OpenJML27
git clone https://github.com/Lennardpy/OpenJML27 OpenJML
git clone -b specs https://github.com/Lennardpy/OpenJML27 Specs
git clone https://github.com/OpenJML/Solvers
git clone https://github.com/OpenJML/JMLAnnotations
git clone https://github.com/OpenJML/openjml.github.io
git clone -b master-21 https://github.com/OpenJML/OpenJMLDemo   # used by the tests
cd OpenJML/OpenJMLsrc
bash configure --with-boot-jdk=/path/to/jdk-27
make openjml          # the compiler; 'make release' builds the release zip in release-temp/
```

The OpenJDK build rejects paths that contain spaces. On macOS with Xcode 26 or later, install the Metal toolchain
first (`xcodebuild -downloadComponent MetalToolchain`). Windows builds run under WSL with Visual Studio. The
[build workflow](.github/workflows/build.yml) builds and releases all five platforms on GitHub Actions.

## Tests

OpenJML's own test suites (`OpenJMLTest`, 135 suites) are the reference. For comparison, upstream OpenJML
(the same `master-21` commit this port is based on) was built on JDK 21 and run on the same machine:

| Build | Passing | Failing |
|---|---|---|
| OpenJML27 (JDK 27) | 4,752 | 150 |
| upstream OpenJML (JDK 21) | 4,742 | 153 |

No test fails here that passes upstream: every remaining failure also fails in upstream's JDK 21 build (they are
mostly long-standing items such as the `QueryPure`/`QuerySecret` suites and a few solver timeouts). Tests whose expected
output depended on JDK 21 behavior (javac message wording, end positions, the JDK 21 library, removed APIs such as
`JApplet`) were updated; the JDK 22–27 language features have new tests in `typechecking`.

Run the tests with `OpenJMLTest/unittests/runpar` (`JOBS=n` sets the parallelism) or a single suite with
`OpenJMLTest/unittests/runtests <suite>`.

## License

GNU General Public License, version 2, with the Classpath Exception, as for OpenJDK and OpenJML; see [LICENSE](LICENSE).
OpenJML is developed by the OpenJML project and its contributors; this repository adds the port to Java 27.

The OpenJML material is partially based upon work supported by the National Science Foundation under Grant No.
ACI-1314674. Any opinions, findings, and conclusions or recommendations expressed in this material are those of the
author(s) and do not necessarily reflect the views of the National Science Foundation.
