package com.volmy.service;

import com.volmy.model.Donor;
import com.volmy.model.Fundraising;
import com.volmy.repository.FundraisingRepository;
import com.volmy.service.fileparser.FundraisingXLSParser;
import com.volmy.service.importcontext.ImportContext;
import com.volmy.service.importcontext.ImportDetails;
import com.volmy.service.importcontext.ImportStatus;
import io.micronaut.http.multipart.CompletedFileUpload;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FundraisingServiceTest {

    @Mock
    private FundraisingRepository repository;

    @Mock
    private FundraisingXLSParser parser;

    @Mock
    private ImportContext importContext;

    @Mock
    private CompletedFileUpload file;

    @InjectMocks
    private FundraisingService service;

    @BeforeEach
    void startImport() {
        lenient().when(importContext.startNew()).thenReturn("import-id");
    }

    @Test
    void savesNewFundraisingAndDonorsInOneBatch() {
        Fundraising candidate = fundraising("New");
        Donor donor = new Donor();
        donor.setName("Donor");
        candidate.addDonor(donor);
        when(parser.parse(file, "import-id")).thenReturn(Collections.singletonList(candidate));

        assertEquals("import-id", service.importFundraisings(file));
        verify(importContext, timeout(5000)).complete("import-id", ImportStatus.SUCCESS, 1, 1, 0);
        verify(repository).saveAll(Collections.singletonList(candidate));
        assertEquals(candidate, donor.getFundraising());
    }

    @Test
    void initializesImportSummaryCountsToZero() {
        ImportDetails details = new ImportDetails("import-id");

        assertEquals(0, details.getTotalRecords());
        assertEquals(0, details.getSuccessfulRecords());
        assertEquals(0, details.getFailedRecords());
    }

    @Test
    void countsDuplicateFundraisingsAsFailedRecords() {
        Fundraising existing = fundraising("Existing");
        Fundraising repeated = fundraising("New");
        when(repository.existsByName("Existing")).thenReturn(true);
        when(parser.parse(file, "import-id")).thenReturn(Arrays.asList(existing, repeated));
        when(repository.saveAll(Collections.singletonList(repeated))).thenReturn(Collections.singletonList(repeated));

        service.importFundraisings(file);

        verify(importContext, timeout(5000)).complete("import-id", ImportStatus.SUCCESS, 2, 1, 1);
    }

    @Test
    void filtersExistingAndLaterRepeatedNamesBeforeSaving() {
        Fundraising existing = fundraising("Existing");
        Fundraising first = fundraising("New");
        Fundraising repeated = fundraising("New");
        Fundraising other = fundraising("Other");
        when(repository.existsByName("Existing")).thenReturn(true);
        when(parser.parse(file, "import-id")).thenReturn(Arrays.asList(existing, first, repeated, other));

        service.importFundraisings(file);
        verify(importContext, timeout(5000)).complete("import-id", ImportStatus.SUCCESS, 4, 2, 2);
        verify(repository).saveAll(Arrays.asList(first, other));
        verify(repository, never()).update(any());
    }

    @Test
    void preservesExactCaseWhenFilteringNames() {
        Fundraising first = fundraising("Case");
        Fundraising second = fundraising("case");
        when(parser.parse(file, "import-id")).thenReturn(Arrays.asList(first, second));

        service.importFundraisings(file);
        verify(importContext, timeout(5000)).complete("import-id", ImportStatus.SUCCESS, 2, 2, 0);
        verify(repository).saveAll(Arrays.asList(first, second));
    }

    @Test
    void completesWhenAllFundraisingsAlreadyExist() {
        when(repository.existsByName("Existing")).thenReturn(true);
        when(parser.parse(file, "import-id")).thenReturn(Collections.singletonList(fundraising("Existing")));

        service.importFundraisings(file);
        verify(importContext, timeout(5000)).complete("import-id", ImportStatus.SUCCESS, 1, 0, 1);
        verify(repository).saveAll(Collections.emptyList());
    }

    private static Fundraising fundraising(String name) {
        Fundraising result = new Fundraising();
        result.setName(name);
        return result;
    }
}
