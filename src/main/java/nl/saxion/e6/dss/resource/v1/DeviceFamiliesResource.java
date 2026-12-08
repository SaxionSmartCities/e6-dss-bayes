package nl.saxion.e6.dss.resource.v1;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.NoResultException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import nl.saxion.e6.dss.api.DeviceFamiliesApi;
import nl.saxion.e6.dss.api.model.DeviceFamilyType;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceCategoryFilter;
import nl.saxion.e6.dss.service.DeviceService;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;

@PermitAll
@RequestScoped
public class DeviceFamiliesResource implements DeviceFamiliesApi {

    @Inject
    private DeviceService deviceService;
    @Inject
    private Logger logger;

    private DeviceFamilyType map(DeviceCategory deviceCategory) {
        return new DeviceFamilyType()
                .id(deviceCategory.getId())
                .categoryEu6(deviceCategory.getCategoryEu6())
                .categoryEu10(deviceCategory.getCategoryEu10())
                .displayName(deviceCategory.getDisplayName())
                .explanation(deviceCategory.getExplanation())
                .standard(deviceCategory.isStandard());
    }

    @Override
    public Response getDeviceFamily(Long deviceFamilyId) {
        logger.debug("Getting device family id {}", deviceFamilyId);
        try {
            var family = deviceService.findDeviceCategory(deviceFamilyId);
            return Response.ok(map(family)).build();
        } catch (NoResultException e) {
            logger.warn("Device family not found: {}", deviceFamilyId);
            return Response.status(Status.NOT_FOUND).build();
        } catch (Exception e) {
            logger.error("Error retrieving device family with id {}", deviceFamilyId, e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @Override
    public Response searchDeviceFamilies(
            String categoryEu6, String categoryEu10, Boolean standardOnly) {
        try {
            var filter = new DeviceCategoryFilter();
            filter.setCategoryEu6(categoryEu6);
            filter.setCategoryEu10(categoryEu10);
            if (standardOnly != null) {
                filter.setStandardOnly(standardOnly);
            }
            var paged = deviceService.getDeviceCategories(null, filter, new Cursor());
            List<DeviceCategory> results =
                    paged.getData() != null ? paged.getData() : Collections.emptyList();
            return Response.ok(results.stream().map(this::map)).build();
        } catch (Exception e) {
            logger.error("Error searching device families", e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }
}
