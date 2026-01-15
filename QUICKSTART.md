# Quick Start Guide

## Setup API Key

### Option 1: Environment Variable (Recommended)

**Windows PowerShell:**
```powershell
$env:TESTOMATIO="testomat_your_api_key_here"
```

**Windows CMD:**
```cmd
set TESTOMATIO=testomat_your_api_key_here
```

**Linux/macOS:**
```bash
export TESTOMATIO=testomat_your_api_key_here
```

### Option 2: Maven Property

```bash
mvn test -Dtestomatio.api.key=testomat_your_api_key_here
```

### Option 3: Properties File

1. Copy `testomat.properties.example` to `testomat.properties`
2. Edit `testomat.properties` and add your API key
3. Run tests: `mvn test`

## Run Tests

```bash
mvn test
```

## Verify Results

1. Check console logs for Testomat.io messages
2. Visit [Testomat.io](https://app.testomat.io) to see test runs
3. Verify test results are reported correctly

## Troubleshooting

- **API key not found**: Ensure `TESTOMATIO` environment variable is set
- **Tests not reported**: Check API key format (should start with `testomat_` or `tstmt_`)
- **Connection errors**: Verify internet connection and Testomat.io service status

