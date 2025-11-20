package com.example.assignment2;

import android.app.DatePickerDialog; // import date picker dialog object for showing pop up calendar
import android.content.Context; // use this object to tell the android device we are currently in this process
import android.content.Intent; // import this object for hyperlink effect
import android.content.SharedPreferences; // use this object to store the data in the file
import android.os.Bundle;
import android.text.Editable; // use this object for the EditText (textbox/textarea), before or after the user clicked inside them
import android.text.TextWatcher; // use this object to keep track of what happened in the EditText (textbox/textarea)
import android.view.View; // import touchscreen object
import android.widget.AdapterView; // import adapter view object for handling dropdown item selection
import android.widget.ArrayAdapter; // import array adapter object for binding arrays to dropdown menu
import android.widget.EditText; // import this object to get text area effect for the user to input data
import android.widget.ImageButton; // import image button object for clickable image as button
import android.widget.Spinner; // import dropdown list object
import android.widget.Toast; // import pop up message object

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.ParseException; // import parse exception object to catch errors during date parsing
import java.text.SimpleDateFormat; // import simple date format object to format and parse date strings
import java.util.Calendar; // import calendar object to work with date and time
import java.util.Date; // import date object to handle date values
import java.util.HashSet; // import hash set object to store notes in SP

public class Note_editor extends AppCompatActivity {

    // initialize UI elements
    EditText editTitle, editDesc, editDueDate; // 3 textbox/textarea
    Spinner spinnerCategory, spinnerStatus; // 2 dropdown lists

    // the user input the task details here and save all the user input
    // into the shared preferences for later use,
    // later we can edit the details or delete the details
    SharedPreferences sharedPreferences;

    int noteId = -1; // default value (-1) means creating new note,
    // if >= 0 means editing existing note
    // we need to know the task ID to be added or modified later
    // different task different ID in the SP object

    boolean isModified = false; // flag to track if note is modified
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd"); // to structure date in the desired format

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_note_editor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // initialize views of UI elements
        ImageButton btnBack = findViewById(R.id.btnBack);
        editTitle = findViewById(R.id.editTitle);
        editDesc = findViewById(R.id.editDesc);
        editDueDate = findViewById(R.id.editDueDate);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerStatus = findViewById(R.id.spinnerStatus);

        // when user click on back button, it will link users back to main page
        btnBack.setOnClickListener(v -> {
            saveNoteIfModified(); // only saves if something changed
            finish(); // close this activity
        });

        // setup dropdown list for category
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(
                this, R.array.category_array, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // setup dropdown list for status
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(
                this, R.array.status_array, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerStatus.setAdapter(statusAdapter);

        // get the intent object from main activity
        Intent intent = getIntent();

        // note id variable transferred from main activity
        noteId = intent.getIntExtra("noteId", -1);

        // load existing note if editing
        if (noteId != -1) { // if note id is not -1, already has item
            Note existingNote = MainActivity.notes.get(noteId); // to edit existing record in the file

            // display the contents that you pull out from the file
            editTitle.setText(existingNote.getTitle());
            editDesc.setText(existingNote.getDesc());
            editDueDate.setText(dateFormat.format(new Date(existingNote.getDueDate())));
            spinnerCategory.setSelection(categoryAdapter.getPosition(existingNote.getCategory()));
            spinnerStatus.setSelection(statusAdapter.getPosition(existingNote.getStatus()));
        }

        // initialize SP
        // open the shared preferences object for user to write data
        // open the file for user to save data into the file
        sharedPreferences = getSharedPreferences("com.example.assignment2", Context.MODE_PRIVATE);

        // text watcher helps watch for changes (real-time) in EditText fields
        TextWatcher watcher = new TextWatcher() {

            // what happen before the changes in the note
            public void beforeTextChanged(CharSequence charSequence, int start, int count, int after) {
                // nothing happen
            }

            // what happen during the changes in the note
            // when the user input data in the note
            public void onTextChanged(CharSequence charSequence, int start, int before, int count) {
                isModified = true; // update isModified value to true because user is editing
            }

            // what happen after the changes in the note
            // after the user leave the note
            public void afterTextChanged(Editable editable) {
                // nothing happen
            }
        };

        // we will have event listeners for title, desc and due date here
        // to listen to the events generated from the note,
        // when the user type inside the note,
        // it saves all the user input into shared preferences
        editTitle.addTextChangedListener(watcher);
        editDesc.addTextChangedListener(watcher);
        editDueDate.addTextChangedListener(watcher);

        // same concept as text watcher but this time for both dropdown lists
        // detect changes for category dropdown list
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                isModified = true; // update isModified value to true because user is editing
            }

            public void onNothingSelected(AdapterView<?> parent) {
                // nothing happen
            }
        });

        // detect changes for status dropdown list
        spinnerStatus.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                isModified = true; // update isModified value to true because user is editing
            }

            public void onNothingSelected(AdapterView<?> parent) {
                // nothing happen
            }
        });

        // use date picker to allow users to pick date
        editDueDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker(); // show the calendar popup
            }
        });
    }

    // runs when activity is paused like users switches to another app
    @Override
    protected void onPause() {
        super.onPause(); // inherits Android original logic
        saveNoteIfModified(); // save if any unsaved changes
    }

    // override what happens when user click back button
    @Override
    public void onBackPressed() {
        saveNoteIfModified(); // save the note if needed
        super.onBackPressed(); // this will call finish(), closes editor and goes back to main
    }

    // only save note if changes are made
    private void saveNoteIfModified() {
        if (isModified) {
            saveNote(); // save changes only when users changed smth
        }
    }

    // create a new note
    // update MainActivity.notes and SP
    private void saveNote() {
        // get all user input, trim to remove white spaces at start and end
        String title = editTitle.getText().toString().trim();
        String desc = editDesc.getText().toString().trim();
        String dateStr = editDueDate.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();
        String status = spinnerStatus.getSelectedItem().toString();

        // validate title filling, note cannot be saved without title
        if (title.isEmpty()) {
            Toast.makeText(this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        // validate due date filling, note cannot be saved without due date
        if (dateStr.isEmpty()) {
            Toast.makeText(this, "Due date cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        long dueDateMillis = 0;
        try { // convert String date to a Long timestamp in milliseconds
            Date parsedDate = dateFormat.parse(dateStr);
            dueDateMillis = parsedDate.getTime();
        } catch (ParseException e) { // validate date format
            Toast.makeText(this, "Invalid date format", Toast.LENGTH_SHORT).show();
            return;
        }

        // if id is not found ( which is by default -1)
        // add new note
        if (noteId == -1) {
            Note note = new Note(
                    String.valueOf(System.currentTimeMillis()), // ID
                    title,
                    desc,
                    dueDateMillis,
                    category,
                    status
            );
            MainActivity.notes.add(note);

            // if id is found, update existing note
        } else {
            Note note = MainActivity.notes.get(noteId);
            note.setTitle(title);
            note.setDesc(desc);
            note.setDueDate(dueDateMillis);
            note.setCategory(category);
            note.setStatus(status);
        }

        saveNotesToPreferences(); // save to SP
        MainActivity.noteAdapter.updateNotes(MainActivity.notes); // notify adapter to refresh UI
        isModified = false; // reset after saving
        Toast.makeText(this, "Note updated successfully", Toast.LENGTH_SHORT).show(); // show successful message
    }

    // save all notes
    // convert each note to a single string
    // stores the set of strings in SP under "notes"
    private void saveNotesToPreferences() {
        HashSet<String> set = new HashSet<>();
        for (Note note : MainActivity.notes) {
            String noteString = note.getId() + "||" +
                    note.getTitle() + "||" +
                    note.getDesc() + "||" +
                    note.getDueDate() + "||" +
                    note.getCategory() + "||" +
                    note.getStatus();
            set.add(noteString);
        }
        sharedPreferences.edit().putStringSet("notes", set).apply();
    }

    // open a pop up calendar
    private void showDatePicker() {
        // create calendar object to get today's year, month and day
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        new DatePickerDialog(this, (view, y, m, d) -> {
            // date is formatted in yyyy/MM/dd format and shown in edit text field
            // year 4 digits, month 2 digits, day 2 digits
            String selectedDate = String.format("%04d/%02d/%02d", y, m + 1, d); // Java month start from Jan (0)
            editDueDate.setText(selectedDate);
        }, year, month, day).show();
    }
}