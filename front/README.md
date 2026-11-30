# Yoga

This project was generated using [Angular CLI](https://github.com/angular/angular-cli) version 19.2.16.

## Start the project

Git clone:

```bash
git clone https://github.com/OpenClassrooms-Student-Center/P5-Full-Stack-testing
```

Go inside folder:

```bash
cd yoga
```

Install dependencies:

```bash
npm install
```

Launch the front-end:

```bash
npm run start
```

The application is then available at `http://localhost:4200`.

## Tests

### Unit tests with Jest

Launch all unit tests:

```bash
npm run test
```

Launch the unit tests in watch mode:

```bash
npm run test:watch
```

Generate the unit test coverage report:

```bash
npm run test:coverage
```

The Jest coverage report is available here:

```text
coverage/jest/lcov-report/index.html
```

The global Jest coverage threshold is set to at least 80% for statements.

### E2E tests with Cypress

Launch the E2E tests in interactive mode:

```bash
npm run e2e
```

Launch the E2E tests in headless mode:

```bash
npm run e2e:ci
```

You can also launch Cypress directly:

```bash
npm run cypress:open
npm run cypress:run
```

The Angular server and coverage instrumentation are started automatically for the E2E tests.

After running the E2E tests, generate the coverage report:

```bash
npm run e2e:coverage
```

The E2E coverage report is available here:

```text
coverage/lcov-report/index.html
```
