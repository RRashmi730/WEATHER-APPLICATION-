import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.net.*;
import org.json.JSONObject;

public class WeatherApp extends JFrame {

    private JTextField cityField;
    private JButton getWeatherButton;
    private JTextArea weatherInfoArea;

    private final String API_KEY = "YOUR_API_KEY"; // Replace with your actual OpenWeatherMap API key

    public WeatherApp() {
        setTitle("Weather App");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // GUI Layout
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        cityField = new JTextField();
        getWeatherButton = new JButton("Get Weather");
        weatherInfoArea = new JTextArea();
        weatherInfoArea.setEditable(false);

        panel.add(cityField, BorderLayout.NORTH);
        panel.add(getWeatherButton, BorderLayout.CENTER);
        panel.add(new JScrollPane(weatherInfoArea), BorderLayout.SOUTH);

        add(panel);

        // Action listener
        getWeatherButton.addActionListener(e -> fetchWeather());

        setVisible(true);
    }

    private void fetchWeather() {
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a city name!");
            return;
        }

        try {
            String urlStr = "https://api.openweathermap.org/data/2.5/weather?q=" +
                    URLEncoder.encode(city, "UTF-8") +
                    "&appid=" + API_KEY + "&units=metric";

            URL url = new URL(urlStr);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream())
            );

            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null)
                sb.append(line);
            br.close();

            // Parse JSON
            JSONObject obj = new JSONObject(sb.toString());
            JSONObject main = obj.getJSONObject("main");
            JSONObject wind = obj.getJSONObject("wind");
            JSONObject weather = obj.getJSONArray("weather").getJSONObject(0);

            StringBuilder output = new StringBuilder();
            output.append("City: ").append(obj.getString("name")).append("\n");
            output.append("Temperature: ").append(main.getDouble("temp")).append(" °C\n");
            output.append("Humidity: ").append(main.getInt("humidity")).append(" %\n");
            output.append("Weather: ").append(weather.getString("description")).append("\n");
            output.append("Wind Speed: ").append(wind.getDouble("speed")).append(" m/s");

            weatherInfoArea.setText(output.toString());

        } catch (Exception ex) {
            weatherInfoArea.setText("Error fetching weather data.\n" + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(WeatherApp::new);
    }
}
