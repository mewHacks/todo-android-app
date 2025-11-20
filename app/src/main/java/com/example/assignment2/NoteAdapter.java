package com.example.assignment2;

import android.content.Context; // use this object to tell android device we are running the process now
import android.graphics.Typeface; // import typeface object to render text
import android.text.format.DateFormat; // import this object to format dates
import android.view.LayoutInflater; // import layout inflater object to inflate xml layouts
import android.view.View; // import touchscreen object
import android.view.ViewGroup;
import android.widget.BaseAdapter; // import this adapter because our list view cannot communicate directly with array list
import android.widget.TextView; // import label object

import androidx.core.content.ContextCompat;

import java.util.ArrayList; // import arraylist object
import java.util.Date; // import date object to handle date values

// NoteAdapter class is to link note objects with note_list_item.xml
// that will be used to show each note in list view

public class NoteAdapter extends BaseAdapter { // customized adapter still follows the base

    private Context context; // give access to system resources, like inflating layout
    private ArrayList<Note> notes; // list of notes displayed
    private LayoutInflater inflater; // convert xml into view

    // constructor
    public NoteAdapter(Context context, ArrayList<Note> notes) {
        this.context = context;
        this.notes = new ArrayList<>(notes);
        this.inflater = LayoutInflater.from(context); // set up layout inflater to convert xml into view
    }

    // update notes list
    public void updateNotes(ArrayList<Note> updatedNotes) {
        this.notes.clear(); // clear current notes list
        this.notes.addAll(updatedNotes); // add new notes list
        notifyDataSetChanged(); // call this method to refresh listview
    }

    // basic adapter methods
    @Override
    public int getCount() {
        return notes.size(); // get number of items to display
    }

    @Override
    public Object getItem(int i) {
        return notes.get(i); // get note at position i
    }

    @Override
    public long getItemId(int i) {
        return i; // get ID (or position)
    }

    // hold references for labels
    // faster access, so findViewById() is not called repeatedly
    static class ViewHolder {
        TextView title, category, status, desc, dueDate;
    }

    // generate UI for each item in the listview
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        Note note = notes.get(position);

        // view recycling
        if (convertView == null) {
            // if convertView is null, inflate a new view
            convertView = inflater.inflate(R.layout.note_list_item, parent, false);
            holder = new ViewHolder();
            holder.title = convertView.findViewById(R.id.tvTitle);
            holder.category = convertView.findViewById(R.id.tvCategory);
            holder.status = convertView.findViewById(R.id.tvStatus);
            holder.desc = convertView.findViewById(R.id.tvDesc);
            holder.dueDate = convertView.findViewById(R.id.tvDueDate);
            convertView.setTag(holder);
        } else { // else reuse old view
            holder = (ViewHolder) convertView.getTag();
        }

        // set note content
        holder.title.setText(note.getTitle()); // display title
        holder.desc.setText(note.getDesc()); // display description

        // format and display due date in the format of Due: yyyy/MM/dd
        Date date = new Date(note.getDueDate());
        String dateText = DateFormat.format("yyyy/MM/dd", date).toString();
        holder.dueDate.setText("Due: " + dateText);

        // set due date color to red if overdue
        if (note.getDueDate() < System.currentTimeMillis() && // if due date is before current time
                !note.getStatus().equalsIgnoreCase("Completed")) { // and not completed
            holder.dueDate.setTextColor(ContextCompat.getColor(context, R.color.red_dark));
        } else {
            holder.dueDate.setTextColor(ContextCompat.getColor(context, R.color.black));
        }

        // setup category
        String category = note.getCategory(); // get category
        holder.category.setText(category); // set category text
        holder.category.setTypeface(null, Typeface.BOLD); // bold category text
        holder.category.setTextColor(ContextCompat.getColor(context, R.color.white)); // set text to white

        // set category chip bg color
        switch (category.toLowerCase()) {
            case "urgent":
                holder.category.setBackgroundResource(R.drawable.chip_urgent_bg);
                break;
            case "important":
                holder.category.setBackgroundResource(R.drawable.chip_important_bg);
                break;
            case "general":
                holder.category.setBackgroundResource(R.drawable.chip_general_bg);
                break;
            case "kiv":
                holder.category.setBackgroundResource(R.drawable.chip_kiv_bg);
                break;
            default:
                holder.category.setBackgroundResource(0); // No background
        }

        // setup status
        holder.status.setText(note.getStatus()); // get and set status text
        holder.status.setTypeface(null, Typeface.BOLD); // bold status text
        holder.status.setTextColor(ContextCompat.getColor(context, R.color.white)); // set text to white

        // set status chip bg color
        String status = note.getStatus().toLowerCase();
        switch (status.toLowerCase()) {
            case "pending":
                holder.status.setBackgroundResource(R.drawable.chip_pending_bg);
                break;
            case "in progress":
                holder.status.setBackgroundResource(R.drawable.chip_in_progress_xml);
                break;
            case "completed":
                holder.status.setBackgroundResource(R.drawable.chip_completed_bg);
                break;
            default:
                holder.status.setBackgroundResource(0);
        }

        return convertView;
    }

}
