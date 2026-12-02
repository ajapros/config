package org.chenile.cconfig.service.impl;

import org.chenile.cconfig.configuration.dao.CconfigRepository;
import org.chenile.cconfig.model.Cconfig;
import org.chenile.cconfig.spi.ConfigContext;
import org.chenile.cconfig.spi.KeyManipulatingConfigRetriever;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DbBasedCconfigRetriever extends KeyManipulatingConfigRetriever {
    @Autowired
    CconfigRepository cconfigRepository;

    /**
     *
     * @param configContext - the context for retrieving
     * @return all the cconfigs that either belong to the custom attribute and trajectory ID or which are global.
     */
    @Override
    public List<Cconfig> retrieveCconfigs(ConfigContext configContext) {
        List<String> customAttributes = new ArrayList<>();
        List<String> trajectoryIds = new ArrayList<>();
        customAttributes.add(Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE);
        customAttributes.add(configContext.getCustomAttribute());
        trajectoryIds.add(Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE);
        trajectoryIds.add(configContext.getTrajectoryId());
        List<Cconfig> rows = new ArrayList<>(
                cconfigRepository.findByModuleNameAndCustomAttributeInAndTrajectoryIdInOrderByKeyNameAscCustomAttributeAsc(
                configContext.getModule(),customAttributes,trajectoryIds));
        // Rows are applied in list order, so the most specific must come last. Sort by specificity, as the
        // classpath layers are: global, tenant, trajectory, tenant + trajectory. (Sorting on the column values
        // put a trajectory row anywhere, and a tenant id such as "ACME" before "__GLOBAL__".)
        rows.sort(Comparator.comparingInt(this::specificity));
        return rows;
    }

    private int specificity(Cconfig row) {
        int specificity = 0;
        if (!isGlobal(row.customAttribute)) specificity += 1;
        if (!isGlobal(row.trajectoryId)) specificity += 2;
        return specificity;
    }

    private boolean isGlobal(String value) {
        return value == null || value.isBlank() || Cconfig.GLOBAL_CUSTOMIZATION_ATTRIBUTE.equals(value);
    }
}