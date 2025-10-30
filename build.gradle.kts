// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    id("com.android.application") version "8.2.0" apply false
}
    /*
    public class MainActivity extends AppCompatActivity {
    Weather weather = new Weather();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        GetWeather getWeather = new GetWeather();
        getWeather.execute();
    }

    class GetWeather extends AsyncTask<Void, Void, Void> {
        String body;

        @Override
        protected Void doInBackground(Void... params) {
            Document d_doc = null;
            try {
                d_doc = Jsoup.connect("https://api.weather.yandex.ru/v2/forecast?lat=58.0154381&lon=56.2622852")
                        .header("X-Yandex-API-Key", "demo_yandex_weather_api_key_ca6d09349ba0")
                        .ignoreContentType(true).get();
                body = d_doc.text();
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (body != null) {
                try {
                    JSONObject jsonObject = new JSONObject(body);
                    JSONArray forecasts = jsonObject.getJSONArray("forecasts");
                    for (ArrayList<HourlyWeather> weatherList : weather.hourlyWeatherData) {
                        weatherList.clear();
                    }
                    for (int i = 0; i < forecasts.length(); i++) {
                        JSONObject dailyForecast = forecasts.getJSONObject(i);
                        JSONArray hours = dailyForecast.getJSONArray("hours");
                        int sumTemp = 0;
                        int count = 0;

                        for (int j = 0; j < hours.length(); j++) {
                            JSONObject hour = hours.getJSONObject(j);
                            int temp = hour.getInt("temp");
                            sumTemp += temp;
                            count++;

                            String time = hour.getString("hour") + ":00";
                            String condition = hour.getString("condition");
                            weather.hourlyWeatherData.get(i).add(new HourlyWeather(time, temp + "°C"));
                        }

                        if (i == 1) {
                            weather.mondayAvgTemp = (sumTemp / count) + "°C";
                        } else if (i == 2) {
                            weather.tuesdayAvgTemp = (sumTemp / count) + "°C";
                        }
                    }
                    addweather();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            super.onPostExecute(result);
            try {
                JSONObject jsonObject = new JSONObject(body);
                TextView textView = findViewById(R.id.textView);
                TextView textView2 = findViewById(R.id.pog);

                String tempValue = jsonObject.getJSONObject("fact").getString("temp") + "°C";
                String condition = jsonObject.getJSONObject("fact").getString("condition");

                textView.setText(tempValue);
                textView2.setText(condition);

                TextView mondayAvgTextView = findViewById(R.id.monday_avg_temp);
                TextView tuesdayAvgTextView = findViewById(R.id.tuesday_avg_temp);

                mondayAvgTextView.setText(weather.mondayAvgTemp);
                tuesdayAvgTextView.setText(weather.tuesdayAvgTemp);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setWeather(View view) {
        setContentView(R.layout.weatherhous);
        addspiner();
        addHourlyWeather(0);
    }

    public void addweather() {
        TextView textView = findViewById(R.id.textView);
        TextView textView2 = findViewById(R.id.pog);
        textView.setText(weather.temp);
        textView2.setText(weather.could);

        TextView mondayAvgTextView = findViewById(R.id.monday_avg_temp);
        TextView tuesdayAvgTextView = findViewById(R.id.tuesday_avg_temp);

        mondayAvgTextView.setText(weather.mondayAvgTemp);
        tuesdayAvgTextView.setText(weather.tuesdayAvgTemp);
    }

    public void addspiner() {
        String[] add = {"Понедельник", "Вторник", "Среда", "Четверг", "Пятница", "Суббота", "Воскресенье"};

        Spinner spinner = findViewById(R.id.spinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, add);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                addHourlyWeather(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                Log.d("Spinner", "No item selected");
            }
        });
    }

    public void addHourlyWeather(int dayIndex) {
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        HourlyWeatherAdapter adapter = new HourlyWeatherAdapter(weather.hourlyWeatherData.get(dayIndex));
        LinearLayoutManager layoutManager = new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
    }

    public void Back(View view) {
        setContentView(R.layout.activity_main);
        GetWeather getWeather = new GetWeather();
        getWeather.execute();
    }
}

public class Weather {
    String temp;
    String could;
    String mondayAvgTemp;
    String tuesdayAvgTemp;
    ArrayList<ArrayList<HourlyWeather>> hourlyWeatherData;

    public Weather() {
        hourlyWeatherData = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            hourlyWeatherData.add(new ArrayList<>());
        }
    }
}

public class HourlyWeather {
    private String time;        // Время
    private String temperature; // Температура

    public HourlyWeather(String time, String temperature) {
        this.time = time;
        this.temperature = temperature;
    }

    public String getTime() {
        return time;
    }

    public String getTemperature() {
        return temperature;
    }
}

public class HourlyWeatherAdapter extends RecyclerView.Adapter<HourlyWeatherAdapter.ViewHolder> {
    private List<HourlyWeather> hourlyWeatherList;

    public HourlyWeatherAdapter(List<HourlyWeather> hourlyWeatherList) {
        this.hourlyWeatherList = hourlyWeatherList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.hourly_weather_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HourlyWeather hourlyWeather = hourlyWeatherList.get(position);
        holder.timeTextView.setText(hourlyWeather.getTime());
        holder.temperatureTextView.setText(hourlyWeather.getTemperature());

        switch (hourlyWeather.getTemperature()) {
            case "cloudy":
                holder.weatherImageView.setImageResource(R.drawable.cloudy);
                break;
            case "sunny":
                holder.weatherImageView.setImageResource(R.drawable.sun);
                break;
            case "rainy":
                holder.weatherImageView.setImageResource(R.drawable.rain);
                break;
        }
    }

    @Override
    public int getItemCount() {
        return hourlyWeatherList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        public TextView timeTextView;
        public TextView temperatureTextView;
        public ImageView weatherImageView;

        public ViewHolder(View view) {
            super(view);
            timeTextView = view.findViewById(R.id.hours);
            temperatureTextView = view.findViewById(R.id.gradus);
            weatherImageView = view.findViewById(R.id.weather_image);
        }
    }
}



<ScrollView
    android:layout_width="match_parent"
    android:layout_height="match_parent">
    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:orientation="vertical">
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:orientation="vertical">
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="100dp"
                android:orientation="vertical">
                <TextView
                    android:id="@+id/textView"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text=""
                    android:textColor="@color/white"
                    android:textSize="40sp"
                    android:textAlignment="center"/>

                <TextView
                    android:id="@id/pog"
                    android:layout_width="match_parent"
                    android:layout_height="491dp"
                    android:text=""
                    android:textAlignment="center"
                    android:textColor="@color/white"
                    android:textSize="30sp" />
            </LinearLayout>
        </LinearLayout>
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:onClick="setWeather"
            android:layout_marginTop="20dp"
            android:orientation="horizontal">
            <TextView
                android:layout_width="150dp"
                android:layout_height="wrap_content"
                android:text="Monday"
                android:textColor="@color/white"
                android:textSize="15sp" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical">
                <TextView
                    android:id="@+id/monday_avg_temp"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text=""
                    android:gravity="right"
                    android:textColor="@color/white"
                    android:textSize="15sp"/>
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="right"
                    android:text="Cloudy"
                    android:textColor="@color/white"
                    android:textSize="15sp" />
            </LinearLayout>
        </LinearLayout>



        <TextView
            android:layout_width="match_parent"
            android:layout_height="2dp"
            android:background="@color/white"
            android:layout_marginTop="10dp"
            android:orientation="horizontal"/>
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="40dp"
            android:onClick="setWeather"
            android:layout_marginTop="20dp"
            android:orientation="horizontal">
            <TextView
                android:layout_width="150dp"
                android:layout_height="wrap_content"
                android:text="Tuesday"
                android:textColor="@color/white"
                android:textSize="15sp" />
            <LinearLayout
                android:layout_width="match_parent"
                android:layout_height="match_parent"
                android:orientation="vertical">
                <TextView
                    android:id="@+id/tuesday_avg_temp"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:text=""
                    android:gravity="right"
                    android:textColor="@color/white"
                    android:textSize="15sp"/>
                <TextView
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:gravity="right"
                    android:text="Rainy"
                    android:textColor="@color/white"
                    android:textSize="15sp" />
            </LinearLayout>
        </LinearLayout>
    </LinearLayout>
</ScrollView>

     */