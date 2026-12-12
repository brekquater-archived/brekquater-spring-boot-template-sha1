// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import org.junit.jupiter.api.Test;

class NoteControllerTest {

    private static final long WELCOME_NOTE = 1;
    private static final long NO_SUCH_NOTE = 42;

    private final NoteController controller = new NoteController(new NoteStore());

    @Test
    void startsWithOneWelcomeNote() {
        assertThat(controller.listNotes(0, 20).items()).extracting(Note::title).containsExactly("Welcome");
    }

    @Test
    void numbersNotesInTheOrderTheyAreAdded() {
        Note second = controller.addNote(new NoteController.NewNote("Second", "Text")).getBody();

        assertThat(second.id()).isEqualTo(2);
        assertThat(controller.listNotes(0, 20).items()).extracting(Note::id).containsExactly(1L, 2L);
    }

    @Test
    void returnsOnlyTheRequestedPage() {
        controller.addNote(new NoteController.NewNote("Second", "Text"));

        assertThat(controller.listNotes(1, 1).items()).extracting(Note::title).containsExactly("Second");
    }

    @Test
    void forgetsADeletedNote() {
        controller.deleteNote(WELCOME_NOTE);

        assertThatExceptionOfType(NoteNotFoundException.class)
                .isThrownBy(() -> controller.findNote(WELCOME_NOTE))
                .withMessage("Note 1 does not exist.");
    }

    @Test
    void refusesToDeleteANoteThatDoesNotExist() {
        assertThatExceptionOfType(NoteNotFoundException.class).isThrownBy(() -> controller.deleteNote(NO_SUCH_NOTE));
    }
}
