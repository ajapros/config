package org.chenile.cconfig.service.impl;

import org.chenile.cconfig.configuration.dao.CconfigRepository;
import org.chenile.cconfig.model.Cconfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * A row saved without a tenant or trajectory applies to everyone; the retriever only matches __GLOBAL__,
 * so the service stores it that way.
 */
class CconfigServiceImplTest {

    @Test
    void aRowWithoutTenantOrTrajectoryIsSavedAsGlobal() {
        Cconfig row = new Cconfig();
        row.customAttribute = null;
        row.trajectoryId = " ";

        Cconfig saved = service().save(row);

        assertEquals(Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE, saved.customAttribute);
        assertEquals(Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE, saved.trajectoryId);
    }

    @Test
    void aTenantAndTrajectoryAreKept() {
        Cconfig row = new Cconfig();
        row.customAttribute = "acme";
        row.trajectoryId = "exp1";

        Cconfig saved = service().save(row);

        assertEquals("acme", saved.customAttribute);
        assertEquals("exp1", saved.trajectoryId);
    }

    private CconfigServiceImpl service() {
        CconfigRepository repository = mock(CconfigRepository.class);
        when(repository.save(any(Cconfig.class))).thenAnswer(call -> call.getArgument(0));
        CconfigServiceImpl service = new CconfigServiceImpl();
        service.cconfigRepository = repository;
        return service;
    }
}
