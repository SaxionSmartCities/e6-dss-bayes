package nl.saxion.e6.dss.resource.v1;

import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.Response.Status;
import nl.saxion.e6.dss.api.BrandsApi;
import nl.saxion.e6.dss.api.model.BrandCategoryType;
import nl.saxion.e6.dss.api.model.BrandType;
import nl.saxion.e6.dss.domain.Brand;
import nl.saxion.e6.dss.filter.BrandFilter;
import nl.saxion.e6.dss.filter.Cursor;
import nl.saxion.e6.dss.service.DeviceService;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.List;

@PermitAll
@RequestScoped
public class BrandsResource implements BrandsApi {

    @Inject
    private DeviceService deviceService;
    @Inject
    private Logger logger;

    private BrandType map(Brand brandType) {
        return new BrandType()
                .id(brandType.getId())
                .displayName(brandType.getDisplayName())
                .brandCategory(BrandCategoryType.fromString(brandType.getBrandCategory().name()))
                .name(brandType.getName());
    }


    @PermitAll
    @Override
    public Response listBrands() {
        try {
            var filter = new BrandFilter();
            var paged =
                    deviceService.getBrands(
                            null, filter, new Cursor());
            List<Brand> results = paged.getData() != null ? paged.getData() : Collections.emptyList();
            return Response.ok(results.stream().map(this::map)).build();
        } catch (Exception e) {
            logger.error("Error searching device types", e);
            return Response.status(Status.INTERNAL_SERVER_ERROR).build();
        }
    }
}
