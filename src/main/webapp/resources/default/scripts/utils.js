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

    return module;
}());