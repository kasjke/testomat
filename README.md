# Testomat.io JUnit 5 Extension

JUnit 5 extension that automatically reports test execution results to [Testomat.io](https://app.testomat.io).

## Features

- Automatic test reporting to Testomat.io
- Custom annotations `@TestId` and `@Title`
- Automatic test run lifecycle management
- Non-intrusive error handling
- Test duration tracking

## Prerequisites

- Java 17+
- Maven 3.6+ or Gradle
- Testomat.io account ([sign up](https://app.testomat.io))
- API key from Settings > Project (starts with `tstmt_`)

## Installation

### Maven

```xml
<dependency>
    <groupId>io.testomat</groupId>
    <artifactId>testomat-junit5</artifactId>
    <version>1.0.0</version>
</dependency>
```

### Gradle

```gradle
dependencies {
    testImplementation 'io.testomat:testomat-junit5:1.0.0'
}
```

## Configuration

### Security Best Practices

**⚠️ Important:** Never commit your API key to version control. Always use environment variables or secure configuration files.

### Setting API Key

The extension reads the API key from the `TESTOMATIO` environment variable. You can set it in several ways:

**Option 1: Environment Variable (Recommended)**

**Linux/macOS:**

```bash
export TESTOMATIO=tstmt_your_api_key_here
mvn test
```

**Windows (PowerShell):**

```powershell
$env:TESTOMATIO="tstmt_your_api_key_here"
mvn test
```

**Windows (CMD):**

```cmd
set TESTOMATIO=tstmt_your_api_key_here
mvn test
```

**Option 2: Maven Property**

Pass the API key as a Maven property:

```bash
mvn test -Dtestomatio.api.key=tstmt_your_api_key_here
```

**Option 3: Properties File (Local Development)**

1. Copy `testomat.properties.example` to `testomat.properties`
2. Add your API key to `testomat.properties`
3. The file is automatically ignored by Git (see `.gitignore`)

**Option 4: Maven Surefire Plugin Configuration**

For project-specific configuration, use Maven properties in `pom.xml`:

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <configuration>
        <environmentVariables>
            <TESTOMATIO>${testomatio.api.key:${env.TESTOMATIO}}</TESTOMATIO>
        </environmentVariables>
    </configuration>
</plugin>
```

This configuration:

- First tries to use Maven property `testomatio.api.key`
- Falls back to environment variable `TESTOMATIO` if property is not set
- Never hardcodes the API key in the source code

## Usage

### Basic Usage

```java
import io.testomat.junit5.TestomatExtension;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestomatExtension.class)
public class MyTest {
    @Test
    void myTest() {
        assert true;
    }
}
```

### Custom Annotations

**@TestId** - Match test with existing test in Testomat.io:

```java
@Test
@TestId("T12345")
void myTest() {
    assert true;
}
```

**@Title** - Custom test title in reports:

```java
@Test
@Title("User Login Test")
void testLogin() {
    assert true;
}
```

**Combining annotations:**

```java
@Test
@TestId("T12345")
@Title("User Login Test")
void testLogin() {
    assert true;
}
```

### Complete Example

```java
package com.example.tests;

import io.testomat.junit5.TestomatExtension;
import io.testomat.junit5.annotation.TestId;
import io.testomat.junit5.annotation.Title;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(TestomatExtension.class)
public class AuthenticationTests {

    @Test
    @TestId("T12345")
    @Title("Successful user login")
    void testSuccessfulLogin() {
        assert true;
    }

    @Test
    @TestId("T12346")
    @Title("Login with invalid credentials")
    void testInvalidLogin() {
        throw new AssertionError("Login should fail");
    }

    @Test
    @Title("Login with expired session")
    void testExpiredSession() {
        assert true;
    }
}
```

## How It Works

The extension automatically:

1. Creates a test run in Testomat.io (before all tests)
2. Reports each test result (passed/failed/skipped)
3. Finishes the test run with total duration (after all tests)

## Test Statuses

- **passed** - Test executed successfully
- **failed** - Test threw an exception or assertion failed
- **skipped** - Test was disabled or aborted

## Error Handling

- If API key is not set, tests run normally but results aren't reported
- If API calls fail, tests continue to execute normally
- Errors are logged but don't interrupt test execution

## Building from Source

```bash
mvn clean install
mvn test
```

## Security

### Best Practices

1. **Never commit API keys** to version control
2. **Use environment variables** in CI/CD pipelines
3. **Use `.gitignore`** to exclude configuration files with secrets
4. **Rotate API keys** regularly
5. **Use different keys** for development, staging, and production

### CI/CD Integration

**GitHub Actions:**

```yaml
env:
  TESTOMATIO: ${{ secrets.TESTOMATIO_API_KEY }}
```

**Jenkins:**

```groovy
environment {
    TESTOMATIO = credentials('testomatio-api-key')
}
```

**GitLab CI:**

```yaml
variables:
  TESTOMATIO: $TESTOMATIO_API_KEY
```

## Troubleshooting

**Tests are not being reported:**

- Verify `TESTOMATIO` environment variable is set correctly
- Check API key format (should start with `tstmt_` or `testomat_`)
- Ensure network access to `https://app.testomat.io`
- Review logs for error messages
- Verify Maven property is set if using `-Dtestomatio.api.key`

**API calls are failing:**

- Check internet connection
- Verify API key is valid and not expired
- Check Testomat.io service status
- Ensure API key has proper permissions

## References

- [Testomat.io](https://app.testomat.io)
- [Testomat.io API Documentation](https://github.com/testomatio/reporter/blob/master/docs/api.md)
- [JUnit 5 Extension Model](https://junit.org/junit5/docs/current/user-guide/#extensions)

## Contributing

Contributions are welcome! Please submit a Pull Request.

## License

MIT License
