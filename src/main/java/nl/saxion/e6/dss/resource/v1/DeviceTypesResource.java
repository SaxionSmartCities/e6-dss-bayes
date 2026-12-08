package nl.saxion.e6.dss.resource.v1;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import nl.saxion.e6.dss.api.DeviceTypesApi;
import nl.saxion.e6.dss.api.model.DecisionRequestType;
import nl.saxion.e6.dss.api.model.DeviceFamilyTypeId;
import nl.saxion.e6.dss.domain.DeviceCategory;
import nl.saxion.e6.dss.domain.DeviceType;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.filter.DeviceTypeFilter;
import nl.saxion.e6.dss.service.DeviceService;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;

@PermitAll
@RequestScoped
public class DeviceTypesResource implements DeviceTypesApi {

    @Inject
    private DeviceService deviceService;
    @Inject
    private Logger logger;

    private DeviceFamilyTypeId map(DeviceCategory deviceCategory) {
        return new DeviceFamilyTypeId()
                .id(deviceCategory.getId());
    }

    private nl.saxion.e6.dss.api.model.DeviceType map(DeviceType deviceType) {
        return new nl.saxion.e6.dss.api.model.DeviceType()
                .id(deviceType.getId())
                .displayName(deviceType.getDisplayName())
                .deviceFamily(map(deviceType.getDeviceCategory()));
    }

    @Override
    public Response estimate(Long deviceTypeId, DecisionRequestType decisionRequestType) {
        return null;
    }

    @PermitAll
    @Override
    public Response getDeviceType(Long deviceTypeId) {
        try {
            var deviceTypeOpt = deviceService.findDeviceType(deviceTypeId);
            if (deviceTypeOpt.isEmpty()) {
                logger.warn("Device type not found: {}", deviceTypeId);
                return Response.status(Status.NOT_FOUND).build();
            }
            return Response.ok(map(deviceTypeOpt.get())).build();
        } catch (Exception e) {
            logger.error("Error retrieving device type with id {}", deviceTypeId, e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PermitAll
    @Override
    public Response searchDeviceTypes(String search, Integer familyId) {
        try {
            var filter = new DeviceTypeFilter();
            if (familyId != null) {
                filter.setDeviceCategory(new DeviceCategory(Long.valueOf(familyId)));
            }
            List<DeviceType> results;
            if (search != null && !search.isBlank()) {
                filter.setSearch(search);
            }
            var paged =
                    deviceService.getDeviceTypes(
                            DeviceType.DEFAULT_GRAPH, filter, new Cursor());
            results = paged.getData() != null ? paged.getData() : Collections.emptyList();
            return Response.ok(results.stream().map(this::map)).build();
        } catch (Exception e) {
            logger.error("Error searching device types", e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }

}
