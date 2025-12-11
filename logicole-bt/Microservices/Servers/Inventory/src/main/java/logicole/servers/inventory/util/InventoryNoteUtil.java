package logicole.servers.inventory.util;

import logicole.common.datamodels.Note;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class InventoryNoteUtil {

    @Inject
    private StringUtil stringUtil;

    public boolean noteIsValid(Note note) {
        boolean retval = true;
        if (note == null || note.userId == null || note.firstName == null || note.lastName == null || note.noteText == null) {
            retval = false;
        }
        return retval;
    }

    public void validateNotesAndPopulateIdAndDate(List<Note> notes) throws ApplicationException {

        if (notes == null || notes.isEmpty()) {
            throw new ApplicationException("The Note array is null.");
        }

        for (Note n1 : notes) {
            if (!noteIsValid(n1)) {
                throw new ApplicationException("Note(s) missing required info.");
            }
            if (n1.noteId == null) {
                n1.noteId = stringUtil.getUUID();
            }
            if (n1.dateCreated == null) {
                n1.dateCreated = new Date();
            }
        }
    }

    public void addOrUpdateNote(List<Note> notes, Note newOrUpdatedNote) throws ApplicationException {

        if (notes == null || newOrUpdatedNote == null) {
            throw new ApplicationException("The Note array and/or Note object is null.");
        }

        boolean updateToExistingNote = false;

        if (!notes.isEmpty() && newOrUpdatedNote.noteId != null) {
            for (Note n : notes) {
                if (n.noteId != null && n.noteId.equals(newOrUpdatedNote.noteId)) {
                    n.noteText = newOrUpdatedNote.noteText;
                    n.firstName = newOrUpdatedNote.firstName;
                    n.lastName = newOrUpdatedNote.lastName;
                    n.section = newOrUpdatedNote.section;
                    n.userId = newOrUpdatedNote.userId;
                    n.dateModified = new Date();
                    updateToExistingNote = true;
                    break;
                }
            }
        }
        if (!updateToExistingNote) {
            if (StringUtil.isEmptyOrNull(newOrUpdatedNote.noteId)) {
                newOrUpdatedNote.noteId = stringUtil.getUUID();
            }
            if (newOrUpdatedNote.dateCreated == null) {
                newOrUpdatedNote.dateCreated = new Date();
            }
            notes.add(newOrUpdatedNote);
        }
    }

    public void addNewNoteToExistingList(List<Note> existingNotes, Note newNote) throws ApplicationException {

        // Validate Note
        if (!noteIsValid(newNote)) {
            throw new ApplicationException("Unable to save Note. Missing required info.");
        }
        // Add Note
        addOrUpdateNote(existingNotes, newNote);
    }

    public void addMultipleNotesToExistingList(List<Note> existingNotes, List<Note> newNotes) throws ApplicationException {

        // Loop through the new Notes, Validate them and populate noteId and dateCreated if needed
        validateNotesAndPopulateIdAndDate(newNotes);

        // New Notes are all valid. Attach to the existing Notes.
        if (existingNotes == null) {
            existingNotes = newNotes;
        } else if (existingNotes.isEmpty()) {
            for (Note n : newNotes) {
                existingNotes.add(n);
            }
        } else {
            for (Note n2 : newNotes) {
                addOrUpdateNote(existingNotes, n2);
            }
        }
    }

    public void removeNoteFromList(List<Note> notes, String noteIdToRemove) throws ApplicationException {

        if (notes == null || noteIdToRemove == null) {
            throw new ApplicationException("Cannot remove Note from list. Null value(s) entered.");
        }

        Note noteToRemove = null;

        for (Note n : notes) {
            if (n.noteId.equals(noteIdToRemove)) {
                noteToRemove = n;
                break;
            }
        }
        if (noteToRemove != null) {
            notes.remove(noteToRemove);
        }
    }

    public void removeMultipleNotesFromList(List<Note> notes, List<String> noteIdsToRemove) throws ApplicationException {

        if (notes == null || noteIdsToRemove == null) {
            throw new ApplicationException("Cannot remove Notes from list. Null value(s) entered.");
        }

        for (String noteId : noteIdsToRemove) {
            removeNoteFromList(notes, noteId);
        }
    }

    // Set method needed for JUnit/Mockito testing
    public void setStringUtil(StringUtil stringUtil) {
        this.stringUtil = stringUtil;
    }
}
