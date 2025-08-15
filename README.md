# Java Calculator

A simple, interactive desktop calculator built in pure Java (Swing) with a small expression engine. No external dependencies.

## Features
- Standard operations: +, -, ×, ÷
- Decimal point, clear (C), backspace (⌫)
- Percent, sign toggle (±)
- Keyboard input: digits, operators, Enter (=), Backspace, Escape (C)
- Expression display and result display

## How to build and run (Windows, JDK 11+)

```
# Compile
javac -d out src\main\java\calculator\core\*.java src\main\java\calculator\ui\*.java

# Run
java -cp out calculator.ui.CalculatorApp
```

If you prefer a single command:
```
javac -d out src\main\java\calculator\**\*.java ; java -cp out calculator.ui.CalculatorApp
```

## Structure
- `calculator.core.ExpressionEvaluator` – parses and evaluates infix expressions
- `calculator.ui.CalculatorApp` – application entry point
- `calculator.ui.CalculatorFrame` – main window and interactions

## Demo Output
<img width="431" height="643" alt="image" src="https://github.com/user-attachments/assets/12956bbe-d457-4d03-89c4-73261938b327" />

<img width="424" height="638" alt="image" src="https://github.com/user-attachments/assets/6f778044-4658-49a4-b2a1-34cdc7e0e530" />

