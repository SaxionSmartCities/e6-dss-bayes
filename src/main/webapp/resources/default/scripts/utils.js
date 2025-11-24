(function () {
    'use strict';
    const module = {};

    module.togglePasswordFieldType = function (checkElement, field) {
        if (checkElement.checked) {
            field.setAttribute("type", "text");
        } else {
            field.setAttribute("type", "password");
        }
    }

    module.hasMultiplePhotoCamDevices = function (photoCamWidget) {
        const photoCam = PF(photoCamWidget);
        const availableDevices = photoCam?.getAvailableDevices();
        if (availableDevices) {
            return availableDevices.then(devices => devices.length > 1);
        }
        return false;
    }

    module.switchPhotoCamDevice = function (photoCam) {
        console.log(`Current camera: ${photoCam.device}`);
        const availableDevices = photoCam?.getAvailableDevices();
        if (availableDevices) {
            availableDevices.then(devices => {
                // devices.forEach(device => {
                //     console.log(device);
                // });
                // If the device is not explicitly set, the first one appears to be selected by default
                if (!photoCam.device) {
                    photoCam.device = devices[0].deviceId;
                }
                const currentDeviceIx = devices.findIndex(device => device.deviceId === photoCam.device);
                // console.log(`Current camera index is ${currentDeviceIx}`);
                const device = devices[(currentDeviceIx + 1) % devices.length];
                photoCam.device = device.deviceId;
                photoCam.reload();
                //console.log(device.getCapabilities());
                // ******
                // Remote command 'savePhotoCamDevice' is defined in device-registration.xhtml
                // ******
                savePhotoCamDevice({'photoCamDevice': device.deviceId, 'photoCamLabel': device.label});
                // saveDevice();
            });
        } else {
            console.log("no devices available");
        }
    }

    window.AppUtils = module;
    return module;
}());