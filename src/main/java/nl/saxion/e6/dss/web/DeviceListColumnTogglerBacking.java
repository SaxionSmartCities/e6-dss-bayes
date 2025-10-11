package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.SessionScoped;
import jakarta.inject.Named;
import nl.saxion.e6.dss.web.common.ColumnTogglerState;

import java.io.Serial;

@Named
@SessionScoped
public class DeviceListColumnTogglerBacking extends ColumnTogglerState {

    @Serial
    private static final long serialVersionUID = 3588201033376589421L;

}
