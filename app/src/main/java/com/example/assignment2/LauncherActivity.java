package com.example.assignment2;

import android.content.Intent; // import intent object for hyperlink use
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat; // import compatible touchscreen object
import androidx.core.view.WindowInsetsCompat;

import java.util.Timer; // import timer object like a stopwatch
import java.util.TimerTask; // import timer task object to run the schedule process or schedule task

public class LauncherActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_launcher);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // create schedule task object
        TimerTask task = new TimerTask() {

            // Run the following schedule task
            @Override
            public void run() {
                // start a new activity or open a new page from LauncherActivity to MainActivity
                startActivity(new Intent(LauncherActivity.this, MainActivity.class));
                // close the current activity with the finish() method
                // or close the current page
                finish();
            }
        };

        // create timer object
        Timer opening = new Timer();

        // run the schedule task every 5 seconds (5000 ms)
        opening.schedule(task, 5000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy(); // inherit Android original logic
    }
}