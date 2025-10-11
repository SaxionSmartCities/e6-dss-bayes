App = {
    init: function () {
        this.wrapper = $(document.body).children('.page-wrapper');
        this.header = $(document.body).children('.page-header');
        this.topbar = this.header.children('.layout-topbar');
        this.menuButton = this.topbar.children('.menu-button');
        this.sidebar = this.wrapper.children('.page-nav');
        this.mask = this.wrapper.children('.layout-mask');

        this._bindEvents();
    },

    _bindEvents: function () {
        const $this = this;

        $(document).off('click').on('click', function (event) {
            if ($this.sidebar.hasClass('active') && !$.contains($this.sidebar.get(0), event.target) && !$this.isMenuButton(event.target)) {
                $this.sidebar.removeClass('active');
                $this.mask.removeClass('active');
            }

        });

        this.menuButton.off('click').on('click', function () {
            $this.sidebar.addClass('active');
            $this.mask.addClass('active');
        });

    },
    isMenuButton: function (element) {
        return $.contains(this.menuButton.get(0), element) || this.menuButton.is(element);
    },
}

App.init();
