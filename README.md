# 💱 Currency Converter

A modern, lightweight desktop application built with Java Swing that provides real-time currency conversion using live exchange rates.

## 🌟 Features

*   **Real-time Exchange Rates**: Fetches the latest data from [ExchangeRate-API](https://www.exchangerate-api.com).
*   **Modern UI**: Clean, responsive interface with a "Dodger Blue" theme and hover effects.
*   **Currency Support**: Supports a wide range of global currencies with auto-populated dropdowns.
*   **Smart Input**: Validates user input to ensure only numbers are entered.
*   **Swap Function**: Quickly switch between "From" and "To" currencies.
*   **Error Handling**: Graceful error management for network issues or invalid keys.

## 🛠️ Technology Stack

*   **Language**: Java 23
*   **GUI Framework**: Swing (AWT/Swing)
*   **Build Tool**: Maven
*   **JSON Parsing**: Google Gson (v2.12.1)
*   **API**: ExchangeRate-API (Standard V6)

## 🚀 Getting Started

### Prerequisites

*   [Java Development Kit (JDK) 23](https://jdk.java.net/23/) or higher.
*   [Maven](https://maven.apache.org/) (optional, if building from source).
*   An API Key from [ExchangeRate-API](https://www.exchangerate-api.com) (Free tier available).

### Installation

1.  **Clone the repository**
    ```bash
    git clone https://github.com/blaxk3/Currency-Converter.git
    cd Currency-Converter
    ```

2.  **Configure API Key**
    *   Navigate to `src/main/resources`.
    *   Open or create `config.properties`.
    *   Add your API key:
        ```properties
        API_KEY=your_api_key_here
        ```

3.  **Build and Run**
    *   **Using Maven**:
        ```bash
        mvn clean compile exec:java -Dexec.mainClass="com.currencyconverter.CurrencyConverter"
        ```
    *   **Using IDE (IntelliJ/Eclipse/VS Code)**:
        *   Open the project.
        *   Reload Maven changes.
        *   Run `src/main/java/com/currencyconverter/CurrencyConverter.java`.

## 📂 Project Structure

```
Currency-Converter/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── currencyconverter/
│   │   │           ├── CurrencyConverter.java  # Main entry point
│   │   │           ├── CurrencyRateAPI.java    # API handling logic
│   │   │           └── UI.java                 # Swing GUI implementation
│   │   └── resources/
│   │       ├── icon/                       # Application icons
│   │       └── config.properties           # API Configuration
├── pom.xml                                 # Maven dependencies
└── README.md                               # Project documentation
```

## 💻 Code Highlights

### API Integration (`CurrencyRateAPI.java`)
Responsible for fetching data from the external API and parsing it using Gson.

```java
public JsonObject getJsonObject(URL url) {
    try {
        HttpURLConnection request = (HttpURLConnection) url.openConnection();
        request.setRequestMethod("GET");
        if (request.getResponseCode() == HttpURLConnection.HTTP_OK) {
            return JsonParser.parseReader(
                new InputStreamReader((InputStream) request.getContent())
            ).getAsJsonObject();
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
    return null;
}
```

### Modern UI Components (`UI.java`)
Custom styled buttons with hover effects for a better user experience.

```java
private JButton createStyledButton(String text, Color bg) {
    JButton btn = new JButton(text);
    btn.setBackground(bg);
    btn.setForeground(Color.WHITE);
    btn.setFocusPainted(false);
    btn.addMouseListener(new MouseAdapter() {
        public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
        public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
    });
    return btn;
}
```

## 📄 License

This project is licensed under the [MIT License](LICENSE).
