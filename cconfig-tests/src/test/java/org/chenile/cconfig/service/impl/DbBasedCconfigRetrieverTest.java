package org.chenile.cconfig.service.impl;

import org.chenile.cconfig.configuration.dao.CconfigRepository;
import org.chenile.cconfig.model.Cconfig;
import org.chenile.cconfig.spi.ConfigContext;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Database overrides must be applied from the least to the most specific row: global, tenant, trajectory,
 * tenant + trajectory. The repository returns them sorted by column values, which is not that order.
 */
class DbBasedCconfigRetrieverTest {

    private static final String GLOBAL = Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE;

    @Test
    void theMostSpecificRowWinsWhateverOrderTheDatabaseReturns() {
        // as the repository would sort them: key, then custom attribute ("ACME" sorts before "__GLOBAL__")
        DbBasedCconfigRetriever retriever = retrieverReturning(
                row("ACME", "exp1", "40"),
                row("ACME", GLOBAL, "20"),
                row(GLOBAL, "exp1", "30"),
                row(GLOBAL, GLOBAL, "10"));

        assertEquals("40", limitFor(retriever, "ACME", "exp1"));
    }

    @Test
    void aTenantRowBeatsTheGlobalRow() {
        DbBasedCconfigRetriever retriever = retrieverReturning(
                row("ACME", GLOBAL, "20"),
                row(GLOBAL, GLOBAL, "10"));

        assertEquals("20", limitFor(retriever, "ACME", null));
    }

    @Test
    void aTrajectoryRowBeatsATenantRow() {
        DbBasedCconfigRetriever retriever = retrieverReturning(
                row(GLOBAL, "exp1", "30"),
                row("acme", GLOBAL, "20"),
                row(GLOBAL, GLOBAL, "10"));

        assertEquals("30", limitFor(retriever, "acme", "exp1"));
    }

    private String limitFor(DbBasedCconfigRetriever retriever, String tenant, String trajectory) {
        ConfigContext context = new ConfigContext("pricing", tenant, trajectory);
        context.allKeys.put("limit", "0");
        retriever.execute(context);
        return String.valueOf(context.allKeys.get("limit"));
    }

    private DbBasedCconfigRetriever retrieverReturning(Cconfig... rows) {
        CconfigRepository repository = mock(CconfigRepository.class);
        when(repository.findByModuleNameAndCustomAttributeInAndTrajectoryIdInOrderByKeyNameAscCustomAttributeAsc(
                anyString(), any(), any())).thenReturn(List.of(rows));
        DbBasedCconfigRetriever retriever = new DbBasedCconfigRetriever();
        retriever.cconfigRepository = repository;
        return retriever;
    }

    private Cconfig row(String customAttribute, String trajectoryId, String value) {
        Cconfig cconfig = new Cconfig();
        cconfig.moduleName = "pricing";
        cconfig.keyName = "limit";
        cconfig.avalue = value;
        cconfig.customAttribute = customAttribute;
        cconfig.trajectoryId = trajectoryId;
        return cconfig;
    }
}
