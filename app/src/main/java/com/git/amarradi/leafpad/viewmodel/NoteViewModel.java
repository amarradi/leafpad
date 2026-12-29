package com.git.amarradi.leafpad.viewmodel;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;

import com.git.amarradi.leafpad.BuildConfig;
import com.git.amarradi.leafpad.Leafpad;
import com.git.amarradi.leafpad.helper.ReleaseNoteHelper;
import com.git.amarradi.leafpad.model.CategoryEntity;
import com.git.amarradi.leafpad.model.Note;
import com.git.amarradi.leafpad.model.NoteEntity;
import com.git.amarradi.leafpad.model.NoteRepository;
import com.git.amarradi.leafpad.model.ReleaseNote;

import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class NoteViewModel extends AndroidViewModel {

    private final MutableLiveData<String> sortModeLiveData;

    private final NoteRepository noteRepository;
    private final LiveData<List<NoteEntity>> allNoteEntities;
    private final LiveData<List<CategoryEntity>> categoriesForSelectedNote;
    private final MediatorLiveData<List<Note>> notesLiveData = new MediatorLiveData<>();
    private final MutableLiveData<Note> selectedNote = new MutableLiveData<>();
    private final MutableLiveData<Note> originalNote = new MutableLiveData<>();
    private final MutableLiveData<Boolean> showHiddenLiveData = new MutableLiveData<>(false);
    private final LiveData<Boolean> isNoteEmpty = Transformations.map(
            selectedNote,
            note -> {
                if (note == null) return true;
                return (note.getTitle() == null || note.getTitle().trim().isEmpty()) &&
                        (note.getBody()  == null || note.getBody().trim().isEmpty());
            }
    );

    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MediatorLiveData<List<Note>> filteredNotes = new MediatorLiveData<>();
    private final MutableLiveData<ReleaseNote> releaseNoteLiveData = new MutableLiveData<>();
    public LiveData<ReleaseNote> getReleaseNote() {
        return releaseNoteLiveData;
    }
    private final MediatorLiveData<List<Object>> combinedNotes = new MediatorLiveData<>();
    public LiveData<List<Object>> getCombinedNotes() { return combinedNotes; }
    private final MediatorLiveData<Boolean> isNoteModified = new MediatorLiveData<>(false);
    public LiveData<Note> getNoteById(String noteId) {
        MediatorLiveData<Note> result = new MediatorLiveData<>();

        LiveData<NoteEntity> source = noteRepository.getNoteById(noteId);

        result.addSource(source, entity -> {
            if (entity == null) return;
            result.setValue(fromEntity(entity));
        });

        return result;
    }

    private final MutableLiveData<List<Long>> originalCategoryIds = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Long>> currentCategoryIds = new MutableLiveData<>(new ArrayList<>());
    public LiveData<List<CategoryEntity>> getCategoriesForSelectedNote() {
        return categoriesForSelectedNote;
    }

    private final LiveData<java.util.Map<String, List<CategoryEntity>>> categoriesByNoteId;
    public LiveData<java.util.Map<String, List<CategoryEntity>>> getCategoriesByNoteId() {
        return categoriesByNoteId;
    }

    private java.util.Map<String, List<CategoryEntity>> latestCategoriesByNoteId = new java.util.HashMap<>();
    private Object releaseNoteHeader;

    public void setReleaseNoteHeader(Object releaseNoteHeader) {
        this.releaseNoteHeader = releaseNoteHeader;
        updateCombinedNotes(); // Liste neu aufbauen
    }

    public Object getReleaseNoteHeader() {
        return releaseNoteHeader;
    }

    private NoteEntity toEntity(Note n) {

        NoteEntity e = new NoteEntity(
                n.getId(),
                n.getTitle() != null ? n.getTitle().trim() : "",
                n.getBody() != null ? n.getBody().trim() : "",
                n.getDate(),
                n.getTime(),
                n.getCreateDate(),
                n.isHide()
        );
        e.isPinned = n.isPinned();
        return e;
    }

    private Note fromEntity(NoteEntity e) {
        Note n = new Note(
                e.title,
                e.body,
                e.notedate,
                e.notetime,
                e.createDate,
                e.hide,
                "",
                e.id
        );
        n.setPinned(e.isPinned);
        return n;
    }


    public void updateSingleNote(Note updatedNote) {
        List<Note> currentNotes = notesLiveData.getValue();
        if (currentNotes == null) {
            currentNotes = new ArrayList<>();
        } else {
            currentNotes = new ArrayList<>(currentNotes); // kopieren, um LiveData nicht direkt zu verändern
        }

        boolean replaced = false;

        for (int i = 0; i < currentNotes.size(); i++) {
            if (currentNotes.get(i).getId().equals(updatedNote.getId())) {
                currentNotes.set(i, updatedNote); // ersetze vorhandene Notiz
                replaced = true;
                break;
            }
        }

        if (!replaced) {
            currentNotes.add(0, updatedNote); // neue Notiz ganz oben einfügen
        }

        notesLiveData.setValue(currentNotes);

        // Wenn du auch combinedNotesLiveData nutzt (z. B. für ReleaseNotes), hier ebenfalls setzen:
        updateCombinedNotes();
    }

    private void updateCombinedNotes() {
        List<Note> visibleNotes = notesLiveData.getValue();
        List<Object> combined = new ArrayList<>();
        if (releaseNoteHeader != null) {
            combined.add(releaseNoteHeader);
        }
        if (visibleNotes != null) {
            combined.addAll(visibleNotes);
        }
        combinedNotes.setValue(combined);
    }

    public void checkAndLoadReleaseNote(Context context) {
        int savedVersion = Leafpad.getCurrentLeafpadVersionCode(context); // default = 0
        int currentVersion = Leafpad.getCurrentVersionCode(context);

        if (savedVersion <= currentVersion) {
                ReleaseNote note = ReleaseNoteHelper.loadReleaseNote(context);
                releaseNoteLiveData.setValue(note);
        } else {
            releaseNoteLiveData.setValue(null);
        }
    }

    public void persist() {
        Note n = selectedNote.getValue();
        if (n == null) return;

        if (isNewEntry(n)) {
            noteRepository.deleteById(n.getId());
            selectedNote.setValue(null);
        } else {
            noteRepository.insert(toEntity(n));
            persistCategoriesForSelectedNote();
            // Text UND Kategorien als gespeichert markieren. Vorher wurden nur Titel/Text
            // übernommen; bei geänderten Kategorien hielt onPause die Notiz danach weiter
            // für ungespeichert und schrieb alles ein zweites Mal.
            markSaved();
        }
    }


    public boolean isNewEntry(Note note) {

        String title = "";
        if (note.getTitle().isEmpty()) {
            title = "";
        } else {
            title = note.getTitle().trim();
        }

        String body;
        if (note.getBody() == null) {
            body = "";
        } else {
            body = note.getBody().trim();
        }
        return title.isEmpty() && body.isEmpty();
    }
    public void updateNoteFromUI(String title, String body) {
        Note current = selectedNote.getValue();
        if (current == null) return;

        boolean changed = false;

        if (!Objects.equals(current.getTitle(), title)) {
            current.setTitle(title);
            changed = true;
        }

        if (!Objects.equals(current.getBody(), body)) {
            current.setBody(body);
            changed = true;
        }

        if (changed) {
            selectedNote.setValue(current); // nur wenn sich wirklich was geändert hat!
        }
    }
    public void updateModificationState() {
        isNoteModified.setValue(hasUnsavedChanges());
    }

    public boolean hasUnsavedChanges() {
        Note current = selectedNote.getValue();
        Note original = originalNote.getValue();

        if (original == null || current == null) {
            return false;
        }

        String currentTitle = current.getTitle() == null ? "" : current.getTitle();
        String currentBody = current.getBody() == null ? "" : current.getBody();
        String originalTitle = original.getTitle() == null ? "" : original.getTitle();
        String originalBody = original.getBody() == null ? "" : original.getBody();

        List<Long> origCats = originalCategoryIds.getValue();
        List<Long> currCats = currentCategoryIds.getValue();

        boolean titleDiff = !currentTitle.equals(originalTitle);
        boolean bodyDiff = !currentBody.equals(originalBody);
        boolean hideDiff = current.isHide() != original.isHide();
        boolean pinDiff = current.isPinned() != original.isPinned();
        boolean catsDiff = !sameIds(origCats, currCats);
        if (BuildConfig.DEBUG) {
            android.util.Log.d("UNSAVED_CHECK",
                    "titleDiff=" + titleDiff +
                            " bodyDiff=" + bodyDiff +
                            " hideDiff=" + hideDiff +
                            " pinDiff=" + pinDiff +
                            " catsDiff=" + catsDiff +
                            " origCats=" + origCats +
                            " currCats=" + currCats +
                            " currentTitle='" + currentTitle + "'" +
                            " originalTitle='" + originalTitle + "'");
        }

        return titleDiff || bodyDiff || hideDiff || pinDiff || catsDiff;
    }
    public NoteViewModel(@NonNull Application application) {
        super(application);

        noteRepository = new NoteRepository(application);
        categoriesByNoteId = Transformations.map(
                noteRepository.getAllActiveNoteCategoryRows(),
                rows -> {
                    java.util.Map<String, List<CategoryEntity>> map = new java.util.HashMap<>();
                    if (rows == null) return map;

                    for (com.git.amarradi.leafpad.model.NoteCategoryRow r : rows) {
                        if (r.noteId == null) continue;

                        List<CategoryEntity> list = map.get(r.noteId);
                        if (list == null) {
                            list = new ArrayList<>();
                            map.put(r.noteId, list);
                        }
                        // CategoryEntity befüllen
                        CategoryEntity c = new CategoryEntity(
                                r.name,
                                r.normalizedName,
                                r.colorHex,
                                r.sortOrder,
                                r.isArchived
                        );
                        c.id = r.categoryId;
                        list.add(c);
                    }
                    return map;
                }
        );

        categoriesForSelectedNote =
                Transformations.switchMap(currentCategoryIds, ids -> {
                    MutableLiveData<List<CategoryEntity>> empty = new MutableLiveData<>();

                    if (ids == null || ids.isEmpty()) {
                        empty.setValue(new ArrayList<>());
                        return empty;
                    }

                    return noteRepository.getCategoriesByIds(ids);
                });

        sortModeLiveData = new MutableLiveData<>(Leafpad.getInstance().getSortMode());
        allNoteEntities = Transformations.switchMap(sortModeLiveData, mode -> noteRepository.getAllNotesSorted(mode));

        notesLiveData.addSource(allNoteEntities, entities -> {
            rebuildNotesList(entities, showHiddenLiveData.getValue());
        });

        notesLiveData.addSource(showHiddenLiveData, showHidden -> {
            rebuildNotesList(allNoteEntities.getValue(), showHidden);
        });

        combinedNotes.addSource(notesLiveData, notes -> updateCombinedNotes());
        combinedNotes.addSource(releaseNoteLiveData, release -> updateCombinedNotes());

        isNoteModified.addSource(selectedNote, n -> checkModified());
        isNoteModified.addSource(originalNote, n -> checkModified());
        filteredNotes.addSource(notesLiveData, notes -> applySearchQuery());
        filteredNotes.addSource(searchQuery, q -> applySearchQuery());
        filteredNotes.addSource(categoriesByNoteId, map -> {
            latestCategoriesByNoteId = (map != null) ? map : new java.util.HashMap<>();
            applySearchQuery();
        });
        isNoteModified.addSource(currentCategoryIds, ids -> checkModified());
        isNoteModified.addSource(originalCategoryIds, ids -> checkModified());

        loadReleaseNote(getApplication().getApplicationContext());
    }

    private void rebuildNotesList(List<NoteEntity> entities, Boolean showHidden) {
        List<Note> notes = new ArrayList<>();

        boolean showOnlyHidden = showHidden != null && showHidden;

        if (entities != null) {
            for (NoteEntity e : entities) {
                if (showOnlyHidden) {
                    if (e.hide) {
                        notes.add(fromEntity(e));
                    }
                } else {
                    if (!e.hide) {
                        notes.add(fromEntity(e));
                    }
                }
            }
        }

        notesLiveData.setValue(notes);
    }

    private void checkModified() {
        Note current = selectedNote.getValue();
        Note original = originalNote.getValue();

        if (original == null || current == null) {
            isNoteModified.setValue(false);
            return;
        }

        boolean contentChanged = !current.equalsContent(original);

        List<Long> origCats = originalCategoryIds.getValue();
        List<Long> currCats = currentCategoryIds.getValue();
        boolean categoriesChanged = !sameIds(origCats, currCats);

        isNoteModified.setValue(contentChanged || categoriesChanged);
    }

    public LiveData<Boolean> getIsNoteModified() {
        return isNoteModified;
    }

    public void setNoteModified(boolean modified) {
        isNoteModified.setValue(modified);
    }

    public void loadReleaseNote(Context context) {
        ReleaseNote note = ReleaseNoteHelper.loadReleaseNote(context);
        releaseNoteLiveData.setValue(note);
    }
    private void applySearchQuery() {
        List<Note> allNotes = notesLiveData.getValue();
        String query = searchQuery.getValue();

        if (allNotes == null || query == null || query.isEmpty()) {
            filteredNotes.setValue(new ArrayList<>());
            return;
        }

        List<Note> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Note note : allNotes) {
            boolean matchTitle = note.getTitle() != null && note.getTitle().toLowerCase().contains(lowerQuery);
            boolean matchBody = note.getBody() != null && note.getBody().toLowerCase().contains(lowerQuery);

            boolean matchCategory = false;
            List<CategoryEntity> categories = latestCategoriesByNoteId.get(note.getId());
            if (categories != null) {
                for (CategoryEntity category : categories) {
                    if (category.name.toLowerCase().contains(lowerQuery)) {
                        matchCategory = true;
                        break;
                    }
                }
            }
            if (matchTitle || matchBody || matchCategory) {
                filtered.add(note);
            }
        }
        filteredNotes.setValue(filtered);
    }
    public void setSearchQuery(String query) {
        searchQuery.setValue(query);
    }

    public LiveData<List<Note>> getSearchResults() {
        return filteredNotes;
    }

    public LiveData<List<Note>> getNotes() {
        return notesLiveData;
    }

    public LiveData<Note> getSelectedNote() {
        return selectedNote;
    }

    public LiveData<Boolean> getShowHidden() {
        return showHiddenLiveData;
    }

    public void setShowHidden(boolean showHidden) {
        showHiddenLiveData.setValue(showHidden);
        loadNotes();
    }

    public void setSortMode(String sortMode) {
        Leafpad.getInstance().saveSortMode(sortMode);
        sortModeLiveData.setValue(sortMode);
    }

    public LiveData<String> getSortMode() {
        return sortModeLiveData;
    }

    public void setNote(Note note) {
        if (note == null) {
            originalNote.setValue(null);
            selectedNote.setValue(null);
        } else {
            originalNote.setValue(note);
            // Copy to compare
            selectedNote.setValue(new Note(note));
            loadCategoryIdsOnce(note.getId());
        }
    }

    // Laufendes einmaliges Laden der Kategorie-IDs (siehe loadCategoryIdsOnce)
    private LiveData<List<Long>> pendingCategoryIdsSource;
    private Observer<List<Long>> pendingCategoryIdsObserver;

    /**
     * Lädt die Kategorie-IDs einer Notiz genau einmal als Ausgangszustand für den Editor.
     *
     * Früher hing hier ein observeForever, der nie entfernt wurde: Jede Auswahl einer Notiz
     * fügte einen weiteren Dauer-Observer hinzu, und alte Observer überschrieben bei jeder
     * DB-Änderung die Kategorien der gerade ausgewählten Notiz.
     */
    private void loadCategoryIdsOnce(String noteId) {
        cancelPendingCategoryIdsLoad();

        LiveData<List<Long>> source = noteRepository.getCategoryIdsForNote(noteId);
        Observer<List<Long>> observer = new Observer<List<Long>>() {
            @Override
            public void onChanged(List<Long> ids) {
                cancelPendingCategoryIdsLoad();

                // Inzwischen eine andere Notiz ausgewählt? Dann gehört das Ergebnis nicht mehr dazu.
                Note selected = selectedNote.getValue();
                if (selected == null || !noteId.equals(selected.getId())) return;

                List<Long> safe = ids != null ? new ArrayList<>(ids) : new ArrayList<>();
                originalCategoryIds.setValue(safe);
                currentCategoryIds.setValue(new ArrayList<>(safe));
            }
        };
        pendingCategoryIdsSource = source;
        pendingCategoryIdsObserver = observer;
        source.observeForever(observer);
    }

    private void cancelPendingCategoryIdsLoad() {
        if (pendingCategoryIdsSource != null && pendingCategoryIdsObserver != null) {
            pendingCategoryIdsSource.removeObserver(pendingCategoryIdsObserver);
        }
        pendingCategoryIdsSource = null;
        pendingCategoryIdsObserver = null;
    }

    @Override
    protected void onCleared() {
        cancelPendingCategoryIdsLoad();
        super.onCleared();
    }

    public void loadNotes() {
        rebuildNotesList(allNoteEntities.getValue(), showHiddenLiveData.getValue());
    }

    public LiveData<NoteEntity> getNoteEntityById(String id) {
        return noteRepository.getNoteById(id);
    }

    public Note toNote(NoteEntity e) {
        if (e == null) return null;

        // Passe Feldnamen an dein NoteEntity an!
        return new Note(
                e.title,
                e.body,
                e.notedate,
                e.notetime,
                e.createDate,
                e.hide,
               "",
                e.id
        );
    }



    public void saveNote(Context context, Note note) {
        noteRepository.insert(toEntity(note));
        persistCategoriesForSelectedNote();
        markSaved();
    }

    public void deleteNote(Context context, Note note) {

        noteRepository.deleteById(note.getId());
        Leafpad.getInstance().setCollapsedNotes(note.getId(), false); // Prefs-Eintrag entfernen
    }

    public static boolean isEmptyEntry(Note note) {
        return note.getBody().isEmpty() && note.getTitle().isEmpty();
    }
    public LiveData<List<Note>> searchNotes(String query) {
        MutableLiveData<List<Note>> result = new MutableLiveData<>();
        List<Note> allNotes = notesLiveData.getValue();

        if (allNotes == null) {
            result.setValue(new ArrayList<>());
            return result;
        }

        List<Note> filtered = new ArrayList<>();
        String lowerQuery = query.toLowerCase();

        for (Note note : allNotes) {
            if ((note.getTitle() != null && note.getTitle().toLowerCase().contains(lowerQuery)) ||
                    (note.getBody() != null && note.getBody().toLowerCase().contains(lowerQuery))) {
                filtered.add(note);
            }
        }

        result.setValue(filtered);
        return result;
    }

    /**
     * Aktuelle Kategorie-Auswahl der Notiz im Editor – inklusive noch nicht gespeicherter
     * Änderungen (vorher kam hier der Stand aus der Datenbank, sodass ein zweites Öffnen
     * des Pickers vor dem Speichern die alte Auswahl zeigte).
     */
    public LiveData<List<Long>> getSelectedCategoryIds() {
        return currentCategoryIds;
    }


    public void markSaved() {
        Note selected = selectedNote.getValue();
        if (selected != null) {
            // originalNote ist das Vergleichsobjekt für hasUnsavedChanges
            // Deep copy!
            originalNote.setValue(new Note(selected)); // Nutze einen Copy-Konstruktor oder einen eigenen Clone
        }
        isNoteModified.setValue(false);
        List<Long> currCats = currentCategoryIds.getValue();
        if (currCats != null) {
            originalCategoryIds.setValue(new ArrayList<>(currCats));
        } else {
            originalCategoryIds.setValue(new ArrayList<>());
        }

    }

    public void setCategoriesForSelectedNote(List<Long> categoryKeys) {
        Note note = selectedNote.getValue();
        if (note == null) return;
        String noteId = note.getId();
        List<Long> safe = categoryKeys != null ? new ArrayList<>(categoryKeys) : new ArrayList<>();
        currentCategoryIds.setValue(safe);

        checkModified();
    }

    /**
     * Gelöschte Kategorie aus der Auswahl der Notiz entfernen. Auch aus dem Originalstand,
     * da die DB die Verknüpfung selbst löscht (CASCADE) – sonst gälte die Notiz als ungespeichert.
     */
    public void onCategoryDeleted(long categoryId) {
        removeCategoryId(originalCategoryIds, categoryId);
        removeCategoryId(currentCategoryIds, categoryId);
    }

    private static void removeCategoryId(MutableLiveData<List<Long>> liveIds, long categoryId) {
        List<Long> ids = liveIds.getValue();
        if (ids == null || !ids.contains(categoryId)) return;

        List<Long> remaining = new ArrayList<>(ids);
        remaining.remove(Long.valueOf(categoryId));
        liveIds.setValue(remaining);
    }

    public LiveData<List<CategoryEntity>> getCategoriesForNote(String noteId) {
        return noteRepository.getCategoriesForNote(noteId);
    }

    private boolean sameIds(List<Long> a, List<Long> b) {
        if (a == null) a = new ArrayList<>();
        if (b == null) b = new ArrayList<>();

        if (a.size() != b.size()) {
            return false;
        }

        // Reihenfolge ist egal → Set-Vergleich
        return new java.util.HashSet<>(a).equals(new java.util.HashSet<>(b));
    }

    public void setSelectedNoteCategory(String newCategoryId) {
        @Nullable Note current = selectedNote.getValue();
        if (current == null) {
            return;
        }

        String oldCategoryId = current.getCategory();

        if (isSameCategory(oldCategoryId, newCategoryId)) {
            // keine echte Änderung → nichts tun
            return;
        }

        current.setCategory(newCategoryId);
        selectedNote.setValue(current);
    }

    private boolean isSameCategory(String a, String b) {
        if (a == b) return true;
        if (a == null || b == null) return false;
        return a.equals(b);
    }


    private void persistCategoriesForSelectedNote() {
        Note note = selectedNote.getValue();
        if (note == null) return;

        String noteId = note.getId();
        if (noteId == null || noteId.trim().isEmpty()) {
            return;
        }

        List<Long> cats = currentCategoryIds.getValue();
        if (cats == null) cats = new ArrayList<>();

        noteRepository.replaceCategoriesForNote(noteId, cats);
    }

    public LiveData<List<CategoryEntity>> getCategoriesForNoteId(String noteId) {
        return noteRepository.getCategoriesForNoteId(noteId);
    }

    public void togglePin(Note note) {
        if(note == null) return;
        noteRepository.setPinned(note.getId(), !note.isPinned());
    }

    /**
     * Schaltet nur das hide-Flag in der DB um. Kategorien und andere Felder
     * bleiben unberührt; die Liste aktualisiert sich über die Room-LiveData.
     */
    public void toggleHide(Note note) {
        if (note == null) return;
        noteRepository.setHidden(note.getId(), !note.isHide());
    }
}