package com.git.amarradi.leafpad;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import com.git.amarradi.leafpad.adapter.NoteAdapter;
import com.git.amarradi.leafpad.adapter.OnReleaseNoteCloseListener;
import com.git.amarradi.leafpad.fragment.NoteActionsBottomSheet;
import com.git.amarradi.leafpad.helper.DialogHelper;
import com.git.amarradi.leafpad.helper.DrawerController;
import com.git.amarradi.leafpad.helper.ShareHelper;
import com.git.amarradi.leafpad.model.Note;
import com.git.amarradi.leafpad.viewmodel.NoteViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity implements SharedPreferences.OnSharedPreferenceChangeListener, OnReleaseNoteCloseListener {

    public RecyclerView recyclerView;
    public NoteAdapter noteAdapter;
    private NoteViewModel noteViewModel;

    private int lastScrollPosition = 0;

    private boolean firstNotesLoad = true;

    private ImageView toolbarTitleIcon;

    private boolean scrollToTopAfterSort = false;

    private DrawerController drawerController;

    @SuppressLint("RestrictedApi")
    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        noteViewModel = new ViewModelProvider(
                this,
                new ViewModelProvider.AndroidViewModelFactory(getApplication())
        ).get(NoteViewModel.class);

        noteViewModel.checkAndLoadReleaseNote(this);
        noteViewModel.getReleaseNote().observe(this, releaseNote -> {
            if (!Leafpad.isReleaseNoteClosed(this) ||
                    Leafpad.getCurrentVersionCode(this) > Leafpad.getCurrentLeafpadVersionCode(this)) {
                noteViewModel.setReleaseNoteHeader(releaseNote);
                Leafpad.resetReleaseNoteClosed(this);
                updateEmptyState();
            } else {
                noteViewModel.setReleaseNoteHeader(null);
            }
        });
        boolean savedShowHidden = Leafpad.getInstance().getSavedShowHidden();
        noteViewModel.setShowHidden(savedShowHidden);

        noteViewModel.getShowHidden().observe(this, showHidden -> {
            updateEmptyState();
            updateToolbarForHiddenState(showHidden);
        });

        noteViewModel.getCombinedNotes().observe(this, combinedList -> {
            noteAdapter.setCombinedList(combinedList);
            invalidateOptionsMenu();

            if (firstNotesLoad) {
                recyclerView.post(() -> recyclerView.scrollToPosition(0));
                firstNotesLoad = false;
            } else if (scrollToTopAfterSort) {
                recyclerView.post(() -> recyclerView.scrollToPosition(0));
                scrollToTopAfterSort = false;
                
            }

            updateEmptyState();
        });

        setupSharedPreferences();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Sidebar (ersetzt den früheren Einstellungs-Bildschirm).
        // Listener erst nach setSupportActionBar setzen, sonst wird er überschrieben.
        drawerController = new DrawerController(
                this,
                findViewById(R.id.drawer_layout),
                findViewById(R.id.nav_view),
                findViewById(R.id.coordinator),
                () -> Leafpad.getInstance().toggleLayoutMode(recyclerView, noteAdapter));
        toolbar.setNavigationOnClickListener(v -> drawerController.open());

        View customTitleView = getLayoutInflater().inflate(R.layout.toolbar_title_with_icon, toolbar, false);

        toolbarTitleIcon = customTitleView.findViewById(R.id.toolbar_title_icon);
        toolbar.addView(customTitleView);
        recyclerView = findViewById(R.id.note_list_view);

        noteAdapter = new NoteAdapter(this, new ArrayList<>(), new NoteClickListener() {
            @Override
            public void onNoteClicked(Note note) {
                // Aktuelle Scrollposition merken
                RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
                if (layoutManager instanceof LinearLayoutManager) {
                    lastScrollPosition = ((LinearLayoutManager) layoutManager).findFirstVisibleItemPosition();
                } else if (layoutManager instanceof StaggeredGridLayoutManager staggered) {
                    int[] firstVisibleItems = staggered.findFirstVisibleItemPositions(null);
                    if (firstVisibleItems != null && firstVisibleItems.length > 0) {
                        lastScrollPosition = firstVisibleItems[0];
                    }
                }

                Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
                intent.putExtra(Leafpad.EXTRA_NOTE_ID, note.getId());
                intent.putExtra("is_new_note", false);
                noteEditLauncher.launch(intent);
            }


            @Override
            public void onNoteIconClicked(Note note, View anchor) {
                showNoteActionsBottomSheet(note);
            }
        },this,
                noteViewModel,
                this);


        recyclerView.setAdapter(noteAdapter);
        // Titel von "Alle ausklappen/einklappen" aktuell halten
        noteAdapter.setExpandStateListener(this::invalidateOptionsMenu);
        RecyclerView.ItemAnimator animator = recyclerView.getItemAnimator();
        if (animator instanceof SimpleItemAnimator) {
            ((SimpleItemAnimator) animator).setSupportsChangeAnimations(false);
        }
        noteViewModel.getCategoriesByNoteId().observe(this, map -> {
            noteAdapter.setCategoriesByNoteId(map);
        });

        Leafpad.getInstance().applyCurrentLayoutMode(recyclerView, noteAdapter);

        ExtendedFloatingActionButton fab = findViewById(R.id.fab_action_add);

        ViewCompat.setOnApplyWindowInsetsListener(fab, (v, insets) -> {
            androidx.core.graphics.Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
            int fabMargin = getResources().getDimensionPixelSize(R.dimen.fab_margin);
            int bottom = systemBars.bottom + fabMargin;
            int right = systemBars.right + fabMargin;
            // Nur bei echter Änderung neu layouten, sonst entsteht auf manchen
            // Geräten (z. B. Android 10) eine Layout-Schleife und der Button flackert.
            if (lp.bottomMargin != bottom || lp.rightMargin != right) {
                lp.bottomMargin = bottom;
                lp.rightMargin = right;
                v.setLayoutParams(lp);
            }
            return insets;
        });

        fab.setOnClickListener(v -> {
            String newNoteId = Note.makeId();
            Intent intent = new Intent(MainActivity.this, NoteEditActivity.class);
            intent.putExtra(Leafpad.EXTRA_IS_NEW_NOTE, true);
            intent.putExtra(Leafpad.EXTRA_NOTE_ID, newNoteId);
            noteEditLauncher.launch(intent);
        });
        if (BuildConfig.DEBUG) {
            fab.setOnLongClickListener(v -> {
                seedTestNotes();
                return true;
            });
        }
        final int fabScrollThreshold = (int) (24 * getResources().getDisplayMetrics().density);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            private int accumulatedDy = 0;

            @Override
            public void onScrollStateChanged(@NonNull RecyclerView rv, int newState) {
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    accumulatedDy = 0;
                    // Liste ganz oben oder nicht scrollbar: Button immer ausgeklappt
                    if (!rv.canScrollVertically(-1) && !fab.isExtended()) {
                        fab.extend();
                    }
                }
            }

            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                // Nur echtes Scrollen durch den Nutzer auswerten. Kleine Layout-
                // Korrekturen (dy = ±1 px) ließen den Button sonst ständig zwischen
                // shrink() und extend() springen.
                if (rv.getScrollState() == RecyclerView.SCROLL_STATE_IDLE) return;
                if ((dy > 0) != (accumulatedDy > 0)) accumulatedDy = 0;
                accumulatedDy += dy;
                if (accumulatedDy > fabScrollThreshold && fab.isExtended()) {
                    fab.shrink();
                    accumulatedDy = 0;
                } else if (accumulatedDy < -fabScrollThreshold && !fab.isExtended()) {
                    fab.extend();
                    accumulatedDy = 0;
                }
            }
        });


    }

    private void seedTestNotes() {
        new Thread(() -> {
            String[] sampleCategories = {"Rezept", "Test"};
            java.text.SimpleDateFormat dateFormat = new java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault());
            java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault());
            String today = dateFormat.format(new java.util.Date());
            String now = timeFormat.format(new java.util.Date());

            com.git.amarradi.leafpad.model.AppDatabase db =
                    com.git.amarradi.leafpad.model.AppDatabase.getInstance(getApplicationContext());

            for (int i = 1; i <= 25; i++) {
                String id = com.git.amarradi.leafpad.model.Note.makeId();

                com.git.amarradi.leafpad.model.NoteEntity entity = new com.git.amarradi.leafpad.model.NoteEntity(
                        id,
                        "Testnotiz " + i,
                        "Das ist der Inhalt von Testnotiz Nummer " + i + ". Lorem ipsum dolor sit amet.",
                        today,
                        now,
                        today,
                        false
                );
                db.noteDao().insert(entity);
            }

            runOnUiThread(() -> noteViewModel.loadNotes());
        }).start();
    }
    private final ActivityResultLauncher<Intent> noteEditLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            Intent data = result.getData();
                            Note updatedNote = data.getParcelableExtra("updated_note");
                            boolean isNewNote = data.getBooleanExtra("is_new_note", false);

                            if (updatedNote != null) {
                                noteViewModel.updateSingleNote(updatedNote);

                                if (isNewNote) {
                                    recyclerView.post(() -> recyclerView.scrollToPosition(0));
                                } else {
                                    recyclerView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                                        @Override
                                        public void onGlobalLayout() {
                                            recyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                            if (recyclerView.getLayoutManager() != null &&
                                                    noteAdapter.getItemCount() > lastScrollPosition) {
                                                recyclerView.scrollToPosition(lastScrollPosition);
                                            }
                                        }
                                    });
                                }
                            }
                        }
                    });

    private void updateToolbarForHiddenState(boolean showHidden) {
        if (showHidden) {
            toolbarTitleIcon.setImageResource(R.drawable.btn_hide);
            toolbarTitleIcon.setVisibility(View.VISIBLE);
        } else {
            toolbarTitleIcon.setVisibility(View.GONE);
        }
    }
    @Override
    public void onReleaseNoteClosed() {
        Leafpad.setReleaseNoteClosed(this);
        Leafpad.setCurrentLeafpadVersionCode(this);
        noteViewModel.setReleaseNoteHeader(null);
        noteViewModel.loadNotes();
        recyclerView.post(this::updateEmptyState);
    }
    private void updateEmptyState() {
        int count = noteAdapter.getItemCount();
        Boolean showOnlyHiddenValue = noteViewModel.getShowHidden().getValue();
        boolean showOnlyHidden = showOnlyHiddenValue != null && showOnlyHiddenValue;
        ImageView emptyElement = findViewById(R.id.emptyElement);
        if (count == 0) {
            emptyElement.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.INVISIBLE);
            if(showOnlyHidden) {
                emptyElement.setImageResource(R.drawable.ic_olive_leafhidden);
            } else {
                emptyElement.setImageResource(R.drawable.ic_olive_leaf);
            }
        } else {
            emptyElement.setVisibility(View.INVISIBLE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void setupSharedPreferences() {
        SharedPreferences sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        sharedPreferences.registerOnSharedPreferenceChangeListener(this);
    }

    private void showNoteActionsBottomSheet(Note note) {
        NoteActionsBottomSheet sheet = NoteActionsBottomSheet.newInstance(note, new NoteActionsBottomSheet.OnNoteActionListener() {

            @Override
            public void onPinToggle(Note note) {
                scrollToTopAfterSort = true;
                noteViewModel.togglePin(note);
            }
            @Override
            public void onHideToggle(Note note) {
                noteViewModel.toggleHide(note);
            }

            @Override
            public void onShare(Note note) {
                ShareHelper.shareNote(MainActivity.this, note);
            }

            @Override
            public void onRemove(Note note) {
                DialogHelper.showDeleteSingleNoteDialog(MainActivity.this, () -> noteViewModel.deleteNote(MainActivity.this, note));
            }
        });
        sheet.show(getSupportFragmentManager(), "note_actions");
    }

    @Override
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
        if ("theme".equals(key)) {
            String newValue = sharedPreferences.getString("theme", "system");
            Leafpad.getInstance().saveTheme(newValue);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
        Leafpad.getInstance().applyCurrentLayoutMode(recyclerView, noteAdapter);
        noteViewModel.loadNotes();
        drawerController.refreshSwitches();
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    @Override
    public boolean onCreateOptionsMenu(@NonNull android.view.Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        android.view.MenuItem item = menu.findItem(R.id.item_show_hidden);

        Boolean showHidden = noteViewModel.getShowHidden().getValue();
        if (showHidden == null) {
            showHidden = false;
        }
        if (showHidden) {
            item.setIcon(getDrawable(R.drawable.btn_hide));
            item.setTitle(getString(R.string.hide_hidden));
        } else {
            item.setIcon(getDrawable(R.drawable.btn_show));
            item.setTitle(getString(R.string.show_hidden));
        }

        MenuItem expandItem = menu.findItem(R.id.item_expand_all);
        if (expandItem != null && noteAdapter != null) {
            expandItem.setTitle(noteAdapter.isAnyExpanded() ? R.string.collapse_all : R.string.expand_all);
        }

        String currentSort = noteViewModel.getSortMode().getValue();
        if (currentSort == null) currentSort = "date_desc";

        int sortItemId;
        switch (currentSort) {
            case "date_asc":
                sortItemId = R.id.sort_date_asc;
                break;
            case "title_asc":
                sortItemId = R.id.sort_title_asc;
                break;
            case "title_desc":
                sortItemId = R.id.sort_title_desc;
                break;
            case "date_desc":
            default:
                sortItemId = R.id.sort_date_desc;
                break;
        }
        MenuItem sortMenuItem = menu.findItem(sortItemId);
        if (sortMenuItem != null) {
            sortMenuItem.setChecked(true);
        }
        return true;
    }

    @SuppressLint("NonConstantResourceId")
    @Override
    public boolean onOptionsItemSelected(@NonNull android.view.MenuItem item) {
        switch (item.getItemId()) {
            case R.id.item_show_hidden:
                toggleShowHidden(item);
                return true;
            case R.id.item_expand_all:
                noteAdapter.setAllExpanded(!noteAdapter.isAnyExpanded());
                invalidateOptionsMenu();
                return true;
            case R.id.action_search:
                Intent searchIntent = new Intent(this, SearchActivity.class);
                startActivity(searchIntent);
                return true;
            case R.id.sort_date_desc:
                changeSortMode("date_desc");
                invalidateOptionsMenu();
                return true;
            case R.id.sort_date_asc:
                changeSortMode("date_asc");
                invalidateOptionsMenu();
                return true;
            case R.id.sort_title_asc:
                changeSortMode("title_asc");
                invalidateOptionsMenu();
                return true;
            case R.id.sort_title_desc:
                changeSortMode("title_desc");
                invalidateOptionsMenu();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    private void toggleShowHidden(MenuItem item) {

        Boolean current = noteViewModel.getShowHidden().getValue();
        if (current == null) {
            current = false;
        }

        boolean newValue = !current;
        noteViewModel.setShowHidden(newValue);

        if (newValue) {
            item.setIcon(getDrawable(R.drawable.btn_hide));
            item.setTitle(getString(R.string.hide_hidden));
        } else {
            item.setIcon(getDrawable(R.drawable.btn_show));
            item.setTitle(getString(R.string.show_hidden));
        }
        Leafpad.getInstance().saveShowHidden(newValue);
    }

    private void changeSortMode(String newMode) {
        String current = noteViewModel.getSortMode().getValue();
        if (newMode.equals(current)) {
            return; // gleiche Sortierung nochmal gewählt: nichts tun
        }
        scrollToTopAfterSort = true;
        noteViewModel.setSortMode(newMode);
        invalidateOptionsMenu();
    }

    public interface NoteClickListener {
        void onNoteClicked(Note note);
        void onNoteIconClicked(Note note, View anchor);
    }
}