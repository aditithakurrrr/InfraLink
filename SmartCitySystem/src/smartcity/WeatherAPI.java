package smartcity;

import javax.swing.*;
import java.io.*;
import java.net.*;
import org.json.*;

public class WeatherAPI extends JFrame {

    public WeatherAPI() {
        setTitle("Weather Info");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(null);

        JLabel label = new JLabel("Fetching weather...");
        label.setBounds(50, 50, 200, 30);
        add(label);

        new Thread(() -> {
            try {
                String apiKey = "your_openweathermap_api_key";
                String city = "Delhi";
                String url = "https://api.openweathermap.org/data/2.5/weather?q=" + city + "&appid=" + apiKey + "&units=metric";
                HttpURLConnection con = (HttpURLConnection) new URL(url).openConnection();
                BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()));
                String response = in.readLine();
                in.close();

                JSONObject obj = new JSONObject(response);
                double temp = obj.getJSONObject("main").getDouble("temp");

                label.setText("Current Temp in " + city + ": " + temp + " °C");
            } catch (Exception e) {
                label.setText("Failed to fetch data");
                e.printStackTrace();
            }
        }).start();

        setVisible(true);
    }
}
