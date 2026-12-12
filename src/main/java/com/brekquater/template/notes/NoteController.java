// SPDX-License-Identifier: Apache-2.0
// Copyright Brekquater

package com.brekquater.template.notes;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * A small notes API that follows the rules of the Brekquater API starter, except that it limits no rates. Copy its shape
 * for your own APIs.
 *
 * <p>The error responses are documented here, next to the operations they belong to; {@code ApiErrors} produces them.
 */
@RestController
@RequestMapping("/notes")
@Tag(name = "Notes", description = "Adding, finding and deleting notes")
@ApiResponse(responseCode = "400", description = "The request is not valid", content = @Content(
        mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
@ApiResponse(responseCode = "404", description = "The note does not exist", content = @Content(
        mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE, schema = @Schema(implementation = ProblemDetail.class)))
class NoteController {

    private static final int MAXIMUM_PAGE = 10_000;
    private static final int MAXIMUM_PAGE_SIZE = 100;
    private static final int MAXIMUM_TITLE_LENGTH = 100;
    private static final int MAXIMUM_CONTENT_LENGTH = 2000;
    private static final String ID_DESCRIPTION = "The note's number";

    private final NoteStore notes;

    NoteController(NoteStore notes) {
        this.notes = notes;
    }

    @Operation(summary = "List notes, one page at a time")
    @GetMapping
    // Without it, the class-level @ApiResponse annotations leave the 200 out of the document.
    @ResponseStatus(HttpStatus.OK)
    NotePage listNotes(
            @Parameter(description = "The page to return, counted from 0")
            @RequestParam(defaultValue = "0") @Min(0) @Max(MAXIMUM_PAGE) int page,
            @Parameter(description = "Notes per page")
            @RequestParam(defaultValue = "20") @Min(1) @Max(MAXIMUM_PAGE_SIZE) int size) {
        return new NotePage(notes.page(page, size));
    }

    @Operation(summary = "Find one note by its number")
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    Note findNote(@Parameter(description = ID_DESCRIPTION) @PathVariable long id) {
        return notes.get(id);
    }

    @Operation(summary = "Add a note")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @ApiResponse(responseCode = "201", headers = @Header(name = "Location", schema = @Schema(type = "string")))
    ResponseEntity<Note> addNote(@Valid @RequestBody NewNote newNote) {
        Note note = notes.add(newNote.title(), newNote.content());
        return ResponseEntity.created(URI.create("/notes/" + note.id())).body(note);
    }

    @Operation(summary = "Delete a note")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteNote(@Parameter(description = ID_DESCRIPTION) @PathVariable long id) {
        notes.remove(id);
    }

    /** One page of notes; an object, so that a total or a link can be added later without breaking clients. */
    @Schema(example = "{\"items\": []}")
    record NotePage(List<Note> items) {}

    /**
     * What a client sends to add a note.
     *
     * @param title a short heading
     * @param content the text of the note
     */
    record NewNote(
            @Schema(example = "Groceries") @NotBlank @Size(max = MAXIMUM_TITLE_LENGTH) String title,
            @Schema(example = "Milk and bread") @NotBlank @Size(max = MAXIMUM_CONTENT_LENGTH) String content) {}
}
