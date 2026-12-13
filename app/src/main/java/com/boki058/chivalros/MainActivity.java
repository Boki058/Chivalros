package com.boki058.chivalros;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MainActivity extends Activity {
    private static final String PREFERENCES = "notes";
    private static final String NOTES_KEY = "items";
    private final List<Note> notes = new ArrayList<>();
    private LinearLayout notesContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadNotes();
        buildScreen();
        renderNotes();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(getColor(R.color.paper));
        root.setPadding(dp(24), dp(28), dp(24), dp(20));
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(dp(24) + insets.getSystemWindowInsetLeft(),
                    dp(28) + insets.getSystemWindowInsetTop(),
                    dp(24) + insets.getSystemWindowInsetRight(),
                    dp(20) + insets.getSystemWindowInsetBottom());
            return insets;
        });

        TextView heading = new TextView(this);
        heading.setText(R.string.screen_title);
        heading.setTextColor(getColor(R.color.ink));
        heading.setTextSize(30);
        heading.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(heading, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView subtitle = new TextView(this);
        subtitle.setText(R.string.notes_subtitle);
        subtitle.setTextColor(getColor(R.color.muted_ink));
        subtitle.setTextSize(15);
        subtitle.setPadding(0, dp(5), 0, dp(20));
        root.addView(subtitle);

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        notesContainer = new LinearLayout(this);
        notesContainer.setOrientation(LinearLayout.VERTICAL);
        scrollView.addView(notesContainer);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1));

        Button addButton = new Button(this);
        addButton.setText(R.string.add_note);
        addButton.setTextColor(getColor(android.R.color.white));
        addButton.setTextSize(16);
        addButton.setAllCaps(false);
        addButton.setBackground(tintedBackground(getColor(R.color.accent), dp(14)));
        addButton.setOnClickListener(view -> showEditor(null));
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(54));
        buttonParams.topMargin = dp(12);
        root.addView(addButton, buttonParams);

        setContentView(root);
    }

    private void renderNotes() {
        notesContainer.removeAllViews();
        if (notes.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText(R.string.empty_notes);
            empty.setTextColor(getColor(R.color.muted_ink));
            empty.setTextSize(16);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(16), dp(24), dp(16), dp(24));
            notesContainer.addView(empty);
            return;
        }

        for (Note note : notes) {
            LinearLayout card = new LinearLayout(this);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setBackground(tintedBackground(getColor(R.color.card), dp(14)));
            card.setPadding(dp(16), dp(14), dp(10), dp(14));

            LinearLayout text = new LinearLayout(this);
            text.setOrientation(LinearLayout.VERTICAL);
            TextView title = new TextView(this);
            title.setText(note.title);
            title.setTextColor(getColor(R.color.ink));
            title.setTextSize(17);
            title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
            TextView body = new TextView(this);
            body.setText(note.body);
            body.setTextColor(getColor(R.color.muted_ink));
            body.setTextSize(14);
            body.setMaxLines(2);
            body.setPadding(0, dp(5), 0, 0);
            text.addView(title);
            if (!note.body.isEmpty()) {
                text.addView(body);
            }
            card.addView(text, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1));

            Button deleteButton = new Button(this);
            deleteButton.setText(R.string.delete);
            deleteButton.setTextColor(getColor(R.color.delete));
            deleteButton.setTextSize(13);
            deleteButton.setAllCaps(false);
            deleteButton.setMinWidth(0);
            deleteButton.setPadding(dp(8), 0, dp(8), 0);
            deleteButton.setBackgroundColor(android.graphics.Color.TRANSPARENT);
            deleteButton.setContentDescription(getString(R.string.delete) + " " + note.title);
            deleteButton.setOnClickListener(view -> confirmDelete(note));
            card.addView(deleteButton);

            card.setOnClickListener(view -> showEditor(note));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(12);
            notesContainer.addView(card, cardParams);
        }
    }

    private void showEditor(Note existing) {
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dp(24), dp(8), dp(24), dp(4));

        EditText title = new EditText(this);
        title.setSingleLine(true);
        title.setHint(R.string.note_title_hint);
        title.setText(existing == null ? "" : existing.title);
        title.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);

        EditText body = new EditText(this);
        body.setHint(R.string.note_body_hint);
        body.setText(existing == null ? "" : existing.body);
        body.setMinLines(5);
        body.setGravity(Gravity.TOP | Gravity.START);
        body.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        fields.addView(title);
        fields.addView(body);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.add_note : R.string.edit_note)
                .setView(fields)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.save, null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(view -> {
                    String noteTitle = title.getText().toString().trim();
                    String noteBody = body.getText().toString();
                    if (noteTitle.isEmpty() && noteBody.trim().isEmpty()) {
                        title.setError(getString(R.string.note_title_hint));
                        return;
                    }
                    if (noteTitle.isEmpty()) {
                        noteTitle = getString(R.string.untitled_note);
                    }
                    if (existing == null) {
                        notes.add(0, new Note(UUID.randomUUID().toString(), noteTitle, noteBody));
                    } else {
                        existing.title = noteTitle;
                        existing.body = noteBody;
                    }
                    saveNotes();
                    renderNotes();
                    dialog.dismiss();
                }));
        dialog.show();
    }

    private void confirmDelete(Note note) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_note_title)
                .setMessage(R.string.delete_note_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    notes.remove(note);
                    saveNotes();
                    renderNotes();
                })
                .show();
    }

    private void loadNotes() {
        String saved = getSharedPreferences(PREFERENCES, MODE_PRIVATE)
                .getString(NOTES_KEY, "[]");
        try {
            JSONArray array = new JSONArray(saved);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                notes.add(new Note(item.getString("id"), item.getString("title"),
                        item.getString("body")));
            }
        } catch (JSONException ignored) {
            notes.clear();
        }
    }

    private void saveNotes() {
        JSONArray array = new JSONArray();
        for (Note note : notes) {
            JSONObject item = new JSONObject();
            try {
                item.put("id", note.id);
                item.put("title", note.title);
                item.put("body", note.body);
                array.put(item);
            } catch (JSONException exception) {
                throw new IllegalStateException(exception);
            }
        }
        getSharedPreferences(PREFERENCES, MODE_PRIVATE).edit()
                .putString(NOTES_KEY, array.toString())
                .apply();
    }

    private GradientDrawable tintedBackground(int color, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(radius);
        return drawable;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private static class Note {
        final String id;
        String title;
        String body;

        Note(String id, String title, String body) {
            this.id = id;
            this.title = title;
            this.body = body;
        }
    }
}
