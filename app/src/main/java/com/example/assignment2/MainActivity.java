package com.example.assignment2;

import android.content.Context; // import this context object to tell android device we are running the process now
import android.content.DialogInterface; // import cha
import android.content.Intent; // import this intent object to create a hyperlink to another activity
import android.content.SharedPreferences; // use this object to store data permanently as a file
import android.os.Bundle;
import android.view.Menu; // import menu bar object
import android.view.MenuInflater; // import this menu inflater object to pop up the menu bar on your screen
import android.view.MenuItem; // import this menu item object to set up menu item on your menu bar
import android.view.View; // import touchscreen object
import android.widget.AdapterView; // import adapter view object to display a list of items
import android.widget.LinearLayout; // import linear layout manager
import android.widget.ListView; // import this list view object to display a list of tasks
import android.widget.Toast; // import dialog message object

import androidx.activity.EdgeToEdge;

import androidx.appcompat.app.AlertDialog; // import this alert dialog object to create the alert dialog box
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton; // import compatible button for better UI
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.chip.Chip; // import chip object

import java.lang.reflect.Field; // import reflection to force show menu icons
import java.util.ArrayList; // import array list object because we have unlimited number of tasks
import java.util.Calendar; // import calendar object for date control
import java.util.Collections; // import collections object
import java.util.Comparator; // import comparator object to compare two items
import java.util.HashSet; // import this hash set object to act as a middleman for us to store data in the SP file

public class MainActivity extends AppCompatActivity {

    // we need to stored the to do list items in the array list
    // because we don't know how many task list item the user can add
    // its better we used arraylist rather than array
    // we used an array adapter here as a middlemen to connect the arraylist with the listview
    // arraylist --> array adapter --> listview
    // we need to share both objects below with another java file
    // to allow them to access the content inside the object
    // thus we use the keyword static below
    static ArrayList<Note> notes = new ArrayList<>();
    static ArrayList<Note> filteredNotes = new ArrayList<>();
    static NoteAdapter noteAdapter;

    Chip chipClear;
    ListView listView;
    LinearLayout emptyStateLayout;
    boolean isFiltered = false;

    // create a menu bar for the app
    public boolean onCreateOptionsMenu(Menu menu) {

        MenuInflater menuInflater = getMenuInflater();  // pop up menu
        menuInflater.inflate(R.menu.main_menu, menu); // get menu from xml

        // force main menu icons to show because Android doesn't by default
        try {
            // get all declared private variables/fields
            Field[] fields = menu.getClass().getDeclaredFields();

            // loop through each field using foreach loop
            // and use Java reflection to access private field called "mOptionalIconsVisible"
            for (Field field : fields) {
                if ("mOptionalIconsVisible".equals(field.getName())) {
                    field.setAccessible(true); // allow access to private field
                    field.setBoolean(menu, true); // display icons in overflow menu
                    break; // stop looping once found and modified
                }
            }
        } catch (Exception e) {
            e.printStackTrace(); // try catch exception for easier debugging
        }

        return super.onCreateOptionsMenu(menu);  // return menu object
    }

    // what happen if the user select a menu item
    public boolean onOptionsItemSelected(MenuItem item) {
        super.onOptionsItemSelected(item);

        // what happen if the user select the menu item - new task
        if (item.getItemId() == R.id.new_task) {
            // create an intent object, we used an explicit intent here
            // bring the user to another page or activity, which is Note_editor page
            Intent intent = new Intent(getApplicationContext(), Note_editor.class);  // open the link and page
            startActivity(intent);
            return true;
        }

        // what happen if the user select the menu item - filter notes
        else if (item.getItemId() == R.id.filter_notes) {

            // create alert dialog to let user select to filter by which type
            // ( Due date / Category / Status )
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Filter By");

            String[] filterTypes = {"Due Date", "Category", "Status"}; // array of filter types

            builder.setItems(filterTypes, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int selectedType) {
                    String filterType = filterTypes[selectedType]; // get selected filter type
                    String[] filterOptions; // array of filter options

                    // when user select each filter type, show different options
                    switch (filterType) {
                        case "Due Date":
                            filterOptions = new String[]{"Due Today", "Due This Week", "Overdue"};
                            break;
                        case "Category":
                            filterOptions = new String[]{"Urgent", "Important", "General", "KIV"};
                            break;
                        case "Status":
                            filterOptions = new String[]{"Pending", "In Progress", "Completed"};
                            break;
                        default: // likely will not execute because ald limit filter type, only for good practice
                            Toast.makeText(MainActivity.this, "Error: Unknown filter type.", Toast.LENGTH_SHORT).show();
                            return;
                    }

                    // create a second alert dialog (inner) to let user select one filter option
                    AlertDialog.Builder subAlertDialog = new AlertDialog.Builder(MainActivity.this);
                    subAlertDialog.setTitle("Select " + filterType);

                    subAlertDialog.setItems(filterOptions, new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialogInterface, int selectedOptionIndex) {
                            String filterOption = filterOptions[selectedOptionIndex]; // get selected filter option

                            filteredNotes.clear(); // clear old filtered list, start with clean state

                            // loop through notes and if match with filter option, add to list
                            for (Note note : notes) {

                                switch (filterType) {
                                    case "Category": // check if match with category
                                        if (note.getCategory().equalsIgnoreCase(filterOption)) {
                                            filteredNotes.add(note);
                                        }
                                        break;

                                    case "Status": // check if match with status
                                        if (note.getStatus().equalsIgnoreCase(filterOption)) {
                                            filteredNotes.add(note);
                                        }
                                        break;

                                    case "Due Date": // check if match with due date
                                        long now = System.currentTimeMillis();
                                        long due = note.getDueDate();

                                        // due today
                                        if (filterOption.equals("Due Today") &&
                                                isSameDay(due, now)) {
                                            filteredNotes.add(note);
                                        }

                                        // due this week
                                        else if (filterOption.equals("Due This Week") &&
                                                isThisWeek(due, now)) {
                                            filteredNotes.add(note);
                                        }

                                        // overdue
                                        else if (filterOption.equals("Overdue") &&
                                                due < now && !note.getStatus().equalsIgnoreCase("Completed")) {
                                            filteredNotes.add(note);
                                        }
                                        break;
                                }
                            }

                            // only show chip and update list if there are matching tasks
                            if (!filteredNotes.isEmpty()){

                                // show chip with selected filter option
                                chipClear.setText("Filter: " + filterOption);
                                chipClear.setVisibility(View.VISIBLE);

                                // only sorted not filtered
                                isFiltered = false;

                                // update the list view with filtered notes
                                noteAdapter.updateNotes(filteredNotes);

                            } else {  // if no record is found with the filter option

                                // inform user no task match
                                Toast.makeText(MainActivity.this, "No tasks match this filter.", Toast.LENGTH_SHORT).show();

                                // ensure chip is hidden
                                chipClear.setVisibility(View.GONE);

                                // maintain original list
                                noteAdapter.updateNotes(notes);
                            }
                        }
                    });

                    // if the user click the cancel button in filter option alert dialog
                    subAlertDialog.setNegativeButton("Cancel", null);
                    subAlertDialog.show();
                }
            });

            // if the user click the cancel button in filter type alert dialog
            builder.setNegativeButton("Cancel", null);
            builder.show(); // show filter type alert dialog
            return true;
        }

        // what happen if the user select the menu item - sort notes
        else if (item.getItemId() == R.id.sort_notes) {

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Sort By");

            // array of sort options
            String[] sortOptions = {"A → Z", "Z → A", "Due Date ↓ ", "Due Date ↑", "Status (Pending → Completed)", "Category (Urgent → KIV)"};

            builder.setItems(sortOptions, new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialogInterface, int selectedOptionIndex) {

                    // list of comparators matching sortOptions index
                    switch (selectedOptionIndex) {
                        case 0: // title arranged in order A → Z
                            Collections.sort(notes, new Comparator<Note>() {
                                @Override
                                public int compare(Note n1, Note n2) {
                                    return n1.getTitle().compareToIgnoreCase(n2.getTitle());
                                    // if n1 comes before n2, returns negative number
                                    // if equal,              returns 0
                                    // if n1 comes after n2,  returns positive number
                                }
                            });
                            break;

                        case 1: // title arranged in order Z → A
                            Collections.sort(notes, new Comparator<Note>() {
                                @Override
                                public int compare(Note n1, Note n2) {
                                    return n2.getTitle().compareToIgnoreCase(n1.getTitle());
                                    // if n2 comes before n1, returns negative number
                                    // if equal,              returns 0
                                    // if n2 comes after n1,  returns positive number
                                }
                            });
                            break;

                        case 2: // due date ↑ (nearest ddl → furthest ddl)
                            Collections.sort(notes, new Comparator<Note>() {
                                @Override
                                public int compare(Note n1, Note n2) {
                                    return Long.compare(n1.getDueDate(), n2.getDueDate()); // smaller = sooner
                                }
                            });
                            break;

                        case 3: // due date ↑ (furthest ddl → nearest ddl)
                            Collections.sort(notes, new Comparator<Note>() {
                                @Override
                                public int compare(Note n1, Note n2) {
                                    return Long.compare(n2.getDueDate(), n1.getDueDate()); // larger = further
                                }
                            });
                            break;

                        case 4: // status (pending → in progress → completed)
                            Collections.sort(notes, new Comparator<Note>() {

                                @Override
                                public int compare(Note n1, Note n2) {
                                    return getStatusRank(n1.getStatus()) - getStatusRank(n2.getStatus());
                                }

                                private int getStatusRank(String status) {
                                    switch (status.toLowerCase()) {
                                        case "pending":
                                            return 0;
                                        case "in progress":
                                            return 1;
                                        case "completed":
                                            return 2;
                                        default:
                                            return 3; // unknown status goes last
                                    }
                                }
                            });
                            break;

                        case 5: // Category (Urgent → Important → General → KIV)
                            Collections.sort(notes, new Comparator<Note>() {

                                @Override
                                public int compare(Note n1, Note n2) {
                                    return getCategoryRank(n1.getCategory()) - getCategoryRank(n2.getCategory());
                                }

                                private int getCategoryRank(String category) {
                                    switch (category.toLowerCase()) {
                                        case "urgent":
                                            return 0;
                                        case "important":
                                            return 1;
                                        case "general":
                                            return 2;
                                        case "kiv":
                                            return 3;
                                        default:
                                            return 4; // unknown category goes last
                                    }
                                }
                            });
                            break;

                        default:
                            // nothing will happen
                            return;
                    }

                    // show chip with selected sort option
                    chipClear.setText("Sort: " + sortOptions[selectedOptionIndex]);
                    chipClear.setVisibility(View.VISIBLE);

                    // flag value to show only sorted not filtered
                    isFiltered = false;

                    // update adapter with sorted notes
                    noteAdapter.updateNotes(notes);

                    // save changes to SP
                    SharedPreferences sharedPreferences = getApplicationContext()
                            .getSharedPreferences("com.example.assignment2", Context.MODE_PRIVATE);

                    // opens a SP file for storage
                    // converts each Note object into a String format
                    // stores them in a HashSet <String>
                    HashSet<String> set = new HashSet<>();
                    for (Note note : notes) {
                        String noteString = note.getTitle() + "||" +
                                note.getDesc() + "||" +
                                note.getDueDate() + "||" +
                                note.getCategory() + "||" +
                                note.getStatus();
                        set.add(noteString);
                    }

                    sharedPreferences.edit().putStringSet("notes", set).apply(); // requires Set<String>

                }
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
            return true;
        }

        // what happen if the user select the menu item - about us
        else if (item.getItemId() == R.id.about_us){
            new AlertDialog.Builder(MainActivity.this)
                    .setIcon(android.R.drawable.ic_dialog_info)
                    .setTitle("About TaskFlow")
                    .setMessage("Welcome to TaskFlow!\n\n" +
                            "TaskFlow is a to-do list app to help you stay organized.\n\n" +
                            "@2025 YH Mobile App. All rights reserved.")
                    .setPositiveButton("OK", null)
                    .show();
            return true;
        }

        return false;  // the user did not select the menu item
    }

    // check if date entered is equal to today
    private boolean isSameDay(long date1, long date2) {

        // create two calendar objects
        Calendar cal1 = Calendar.getInstance();
        cal1.setTimeInMillis(date1);
        Calendar cal2 = Calendar.getInstance();
        cal2.setTimeInMillis(date2);

        // compares the year and the day of the year
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    // check if date entered is within this week
    // targetDate is the date to be checked
    // now is the current date time
    private boolean isThisWeek(long targetDate, long now) {

        // create calendar object for current date/time
        Calendar calNow = Calendar.getInstance();

        // set Monday as the first day of week
        calNow.setFirstDayOfWeek(Calendar.MONDAY);
        calNow.setTimeInMillis(now);

        // gets current week and year
        int currentWeek = calNow.get(Calendar.WEEK_OF_YEAR);
        int currentYear = calNow.get(Calendar.YEAR);

        // create calendar object for date to be checked
        Calendar calTarget = Calendar.getInstance();

        // set Monday as the first day of week
        calTarget.setFirstDayOfWeek(Calendar.MONDAY);
        calTarget.setTimeInMillis(targetDate);

        // gets target date's week and year
        int targetWeek = calTarget.get(Calendar.WEEK_OF_YEAR);
        int targetYear = calTarget.get(Calendar.YEAR);

        // compare the current date's week number and year with the target date
        return currentWeek == targetWeek && currentYear == targetYear;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // set up the toolbar
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolBar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("TaskFlow"); // set the title as customized app name
        toolbar.setOverflowIcon(ContextCompat.getDrawable(this, R.drawable.ic_menu)); // ensures overflow menu icon appears

        // initialize views
        listView = findViewById(R.id.listView); // get the list view object from xml files
        emptyStateLayout = findViewById(R.id.emptyStateLayout); // empty state layout manager
        chipClear = findViewById(R.id.chipClear); // chip to clear current filter/sort
        AppCompatButton btnAdd = findViewById(R.id.btnAdd); // add button to add new note

        // make clear chip hidden, by default no filter/sort is applied
        chipClear.setVisibility(View.GONE);

        // setup the shared preferences object in this app
        // for private use only, the SP aka file can be accessed by this app only
        SharedPreferences sharedPreferences =
                getApplicationContext().getSharedPreferences
                        ("com.example.assignment2", Context.MODE_PRIVATE);

        // get saved notes using key "notes"
        HashSet<String> set = (HashSet<String>)
                sharedPreferences.getStringSet("notes", null);

        notes.clear(); // clear notes at start

        // the shared preferences object cannot work directly with the arraylist
        // this app will stored all the user input into array list first
        // then convert the arraylist into hash set before we can save the user input into SP
        // user input --> array list --> hash set --> shared preferences
        // array list cannot --> shared preferences, need hash set as middlemen

        // if the set is not empty, got user input
        if (set != null) {
            for (String noteString : set) {
                String[] parts = noteString.split("\\|\\|");
                if (parts.length == 6) {
                    Note note = new Note(parts[0], parts[1], parts[2], // 0: id, 1: title, 2: desc
                            Long.parseLong(parts[3]), // 3: due date need to be parsed
                            parts[4], parts[5]); // 4: category, 5: status
                    notes.add(note);
                }
            }
        }

        // if the set is empty, add default example note
        if (notes.isEmpty()) {
            notes.add(new Note(
                    String.valueOf(System.currentTimeMillis()),
                    "Example note",
                    "Tap + to create your first task.",
                    System.currentTimeMillis(),
                    "General",
                    "Pending"));

            // save the example note
            saveNotesToPreferences(notes);
        }

        // show/hide empty state based on if there is note in list view
        if (notes.isEmpty()) {
            emptyStateLayout.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }

        // the above code used to check whether the array list
        // is empty or not, if its empty display nothing, and add nothing
        // because this is the first time we used the app, there are no user
        // input in the shared preferences

        // use a custom array adapter object to attach the notes arraylist to the
        // list view and display the notes array list details in the list view
        // notes array list --> array adapter --> list view
        // list view cannot read data directly from arraylist , need array adapter

        // display notes in a listview
        noteAdapter = new NoteAdapter(this, notes);
        listView.setAdapter(noteAdapter);

        // what happen if the user click the items (notes) in the listview
        // edit the existing note
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {

            // override the abstract method
            // use an intent object to bring the user to another page
            // send the intent object to another page
            // the intent object contains noteID to let the app know
            // which task the user wish to edit
            // which record in the file the user wish to edit here
            public void onItemClick
            (AdapterView<?> adapterView, View view, int i, long l) {

                Intent intent = new Intent(getApplicationContext(),
                        Note_editor.class);
                intent.putExtra("noteId", i);
                startActivity(intent);

            }

        });

        // when the user long press the item (note) in the list view
        // delete the existing note
        listView.setOnItemLongClickListener
                (new AdapterView.OnItemLongClickListener() {

                    public boolean onItemLongClick
                            (AdapterView<?> adapterView, View view, int i, long l) {

                        final int itemToDelete = i;  // which item the user wish to delete

                        // create a new alert dialog box
                        new AlertDialog.Builder(MainActivity.this)
                                .setIcon(android.R.drawable.ic_dialog_alert)
                                .setTitle("Are you sure?")
                                .setMessage("Do you want to delete this note?")

                                // if the user click yes button
                                .setPositiveButton("Yes",
                                        new DialogInterface.OnClickListener() {

                                            public void onClick(DialogInterface dialogInterface, int i) {

                                                // remove items on the notes array list
                                                notes.remove(itemToDelete);

                                                // update the listview via custom array adapter
                                                noteAdapter.updateNotes(notes);

                                                // call save note method
                                                saveNotesToPreferences(notes);

                                                // if there is no note, show empty icon + prompt user to add note
                                                if (notes.isEmpty()) {
                                                    emptyStateLayout.setVisibility(View.VISIBLE);
                                                    listView.setVisibility(View.GONE);
                                                } else {
                                                    emptyStateLayout.setVisibility(View.GONE);
                                                    listView.setVisibility(View.VISIBLE);
                                                }
                                            }
                                        })

                                // if the the user click no button
                                .setNegativeButton("No", null)
                                .show();

                        return true;
                    }
                });

        // when user clicks add button, start a new activity (note editor)
        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) { // links to note_editor page to create new note
                Intent intent = new Intent(getApplicationContext(), Note_editor.class);
                startActivity(intent);
            }
        });

        // when the user clicks on clear chip
        chipClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                // restore clear chip original invisible and no word state
                chipClear.setVisibility(View.GONE);
                chipClear.setText("");

                // restore full list (not filtered, not sorted)
                noteAdapter.updateNotes(notes);
            }
        });

    }

    // whenever mainActivity pauses (user exit program), save list
    @Override
    protected void onPause() {
        super.onPause();
        saveNotesToPreferences(notes);
    }

    @Override
    protected void onResume() {
        super.onResume();

        SharedPreferences sharedPreferences = getSharedPreferences("com.example.assignment2", Context.MODE_PRIVATE);
        HashSet<String> set = (HashSet<String>) sharedPreferences.getStringSet("notes", null);

        notes.clear();

        if (set != null) {
            for (String noteString : set) {
                String[] parts = noteString.split("\\|\\|");
                if (parts.length == 6) {
                    Note note = new Note(parts[0], parts[1], parts[2], // 0: id, 1: title, 2: desc
                            Long.parseLong(parts[3]), // 3: due date need to be parsed
                            parts[4], parts[5]); // 4: category, 5: status
                    notes.add(note);
                }
            }
        }

        // show/hide empty state based on if there is note in list view
        if (notes.isEmpty()) { // only show empty state when there is no note
            emptyStateLayout.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
        } else {
            emptyStateLayout.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
        }

        // update adapter
        noteAdapter.updateNotes(notes);

        // hide the clear chip when returning from adding a note, so logic is smooth
        chipClear.setVisibility(View.GONE);
    }

    // save to SP
    private void saveNotesToPreferences(ArrayList<Note> notesList) {

        // open the shared preferences object for user to write data
        // open the file for user to save data into the file
        SharedPreferences sharedPreferences = getSharedPreferences("com.example.assignment2", MODE_PRIVATE);

        // convert the notes array list into hash set
        // because SP cannot read data from notes array list
        HashSet<String> set = new HashSet<>();

        // save list in the same format
        for (Note n : notesList) {
            set.add(n.getId() + "||" +
                    n.getTitle() + "||" +
                    n.getDesc() + "||" +
                    n.getDueDate() + "||" +
                    n.getCategory() + "||" +
                    n.getStatus());
        }

        // open the SP in edit mode
        // put() to put new data into SP, apply() to save all changes
        // you can edit or delete one item at one time only
        sharedPreferences.edit().putStringSet("notes", set).apply();
    }

}