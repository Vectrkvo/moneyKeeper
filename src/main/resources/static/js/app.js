/*
 * moneyKeeper desktop UI.
 *
 * JavaFX WebView does not render native `input[type=number]` spinners and fires `change`
 * on `<select>` unreliably, so the amount field, the date field and the category picker
 * are plain HTML/CSS/JS widgets. Everything here must also work in a normal browser.
 *
 * All widgets are initialised from the DOM (classes / data-attributes), never from
 * hard-coded ids, because the same controls appear twice on the page: in the "new
 * operation" form and inside the edit modal.
 */
(function () {
    'use strict';

    var MONTHS = ['Январь', 'Февраль', 'Март', 'Апрель', 'Май', 'Июнь',
        'Июль', 'Август', 'Сентябрь', 'Октябрь', 'Ноябрь', 'Декабрь'];
    var WEEKDAYS = ['Пн', 'Вт', 'Ср', 'Чт', 'Пт', 'Сб', 'Вс'];

    function pad(value) {
        return value < 10 ? '0' + value : String(value);
    }

    function each(list, callback) {
        Array.prototype.forEach.call(list, callback);
    }

    /* ---------------------------------------------------------------- amount */

    function initAmount(input) {
        var wrapper = input.closest('.stepper');
        if (!wrapper) {
            return;
        }

        function normalize() {
            var raw = input.value.replace(/\s/g, '').replace(',', '.');
            var parsed = parseFloat(raw);
            if (isNaN(parsed)) {
                return null;
            }
            return Math.round(parsed * 100) / 100;
        }

        function format(value) {
            return value.toFixed(2).replace('.', ',');
        }

        function step(direction, multiplier) {
            var current = normalize();
            var next = (current === null ? 0 : current) + direction * multiplier;
            if (next < 0) {
                next = 0;
            }
            input.value = next === 0 ? '' : format(next);
        }

        each(wrapper.querySelectorAll('.stepper__btn'), function (button) {
            button.addEventListener('click', function (event) {
                var direction = parseInt(button.getAttribute('data-step'), 10) || 1;
                // Shift multiplies the step so large amounts need fewer clicks.
                step(direction, event.shiftKey ? 10 : 1);
                input.focus();
            });
        });

        // Keep only digits, one decimal separator and at most two decimals.
        input.addEventListener('input', function () {
            var cleaned = input.value.replace(/[^\d.,]/g, '');
            var separator = cleaned.indexOf(',') >= 0 ? ',' : '.';
            var parts = cleaned.replace(/[.,]/g, separator).split(separator);
            var result = parts[0];
            if (parts.length > 1) {
                result += separator + parts[1].slice(0, 2);
            }
            if (result !== input.value) {
                input.value = result;
            }
        });

        input.addEventListener('keydown', function (event) {
            if (event.key === 'ArrowUp' || event.key === 'ArrowDown') {
                event.preventDefault();
                step(event.key === 'ArrowUp' ? 1 : -1, 1);
            }
        });

        // Server expects a decimal point value; send a normalized one.
        if (input.form) {
            input.form.addEventListener('submit', function () {
                var value = normalize();
                input.value = value === null ? '' : value.toFixed(2);
            });
        }
    }

    /* ------------------------------------------------------------------ date */

    function toIso(date) {
        return date.getFullYear() + '-' + pad(date.getMonth() + 1) + '-' + pad(date.getDate());
    }

    function parseIso(value) {
        var match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(value || '');
        if (!match) {
            return null;
        }
        var date = new Date(parseInt(match[1], 10), parseInt(match[2], 10) - 1, parseInt(match[3], 10));
        return isNaN(date.getTime()) ? null : date;
    }

    function formatRu(date) {
        return pad(date.getDate()) + '.' + pad(date.getMonth() + 1) + '.' + date.getFullYear();
    }

    function digitsToIso(digits) {
        if (digits.length !== 8) {
            return null;
        }
        return parseIso(digits.slice(4, 8) + '-' + digits.slice(2, 4) + '-' + digits.slice(0, 2));
    }

    function initDate(root) {
        var input = root.querySelector('[data-date-input]');
        var popup = root.querySelector('[data-date-picker]');
        if (!input || !popup) {
            return;
        }

        var today = new Date();
        today.setHours(0, 0, 0, 0);
        var iso = root.getAttribute('data-iso-date') || '';
        var viewMonth = null;

        function setValue(date) {
            iso = toIso(date);
            input.value = formatRu(date);
        }

        function shownDate() {
            return parseIso(iso) || today;
        }

        function render() {
            var selected = shownDate();
            if (!viewMonth) {
                viewMonth = new Date(selected.getFullYear(), selected.getMonth(), 1);
            }
            var year = viewMonth.getFullYear();
            var month = viewMonth.getMonth();

            var html = '<div class="calendar__head">' +
                '<button type="button" class="calendar__nav" data-nav="-1" aria-label="Предыдущий месяц">‹</button>' +
                '<span class="calendar__title">' + MONTHS[month] + ' ' + year + '</span>' +
                '<button type="button" class="calendar__nav" data-nav="1" aria-label="Следующий месяц">›</button>' +
                '</div><div class="calendar__grid">';

            WEEKDAYS.forEach(function (day) {
                html += '<span class="calendar__weekday">' + day + '</span>';
            });

            var first = new Date(year, month, 1);
            var offset = (first.getDay() + 6) % 7; // Monday-first grid
            var daysInMonth = new Date(year, month + 1, 0).getDate();

            for (var i = 0; i < offset; i++) {
                html += '<span class="calendar__cell calendar__cell--empty"></span>';
            }
            for (var day = 1; day <= daysInMonth; day++) {
                var current = new Date(year, month, day);
                var classes = 'calendar__cell';
                if (current.getTime() === selected.getTime()) {
                    classes += ' calendar__cell--selected';
                }
                if (current.getTime() > today.getTime()) {
                    classes += ' calendar__cell--disabled';
                } else if (current.getDay() === 0 || current.getDay() === 6) {
                    classes += ' calendar__cell--weekend';
                }
                var disabled = current.getTime() > today.getTime();
                html += '<button type="button" class="' + classes + '"' +
                    (disabled ? ' disabled' : '') +
                    ' data-day="' + day + '">' + day + '</button>';
            }
            html += '</div><div class="calendar__foot">' +
                '<button type="button" class="calendar__today" data-today>Сегодня</button></div>';

            popup.innerHTML = html;

            each(popup.querySelectorAll('[data-nav]'), function (nav) {
                nav.addEventListener('click', function () {
                    var delta = parseInt(nav.getAttribute('data-nav'), 10);
                    viewMonth = new Date(year, month + delta, 1);
                    render();
                });
            });
            each(popup.querySelectorAll('[data-day]'), function (cell) {
                cell.addEventListener('click', function () {
                    setValue(new Date(year, month, parseInt(cell.getAttribute('data-day'), 10)));
                    close();
                });
            });
            var todayButton = popup.querySelector('[data-today]');
            if (todayButton) {
                todayButton.addEventListener('click', function () {
                    setValue(new Date());
                    viewMonth = null;
                    close();
                });
            }
        }

        function open() {
            viewMonth = null;
            render();
            popup.hidden = false;
            input.setAttribute('aria-expanded', 'true');
        }

        function close() {
            popup.hidden = true;
            input.setAttribute('aria-expanded', 'false');
        }

        // Show a human-readable value; the ISO one lives in data-iso-date.
        if (iso) {
            var parsed = parseIso(iso);
            input.value = parsed ? formatRu(parsed) : iso;
        }

        input.addEventListener('focus', function () {
            if (popup.hidden) {
                open();
            }
            input.select();
        });

        input.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                close();
                return;
            }
            if (event.key === 'Enter') {
                event.preventDefault();
                close();
            }
        });

        // Manual entry: 04112026 becomes 04.11.2026.
        input.addEventListener('input', function () {
            var digits = input.value.replace(/\D/g, '').slice(0, 8);
            var formatted = digits;
            if (digits.length > 2) {
                formatted = digits.slice(0, 2) + '.' + digits.slice(2);
            }
            if (digits.length > 4) {
                formatted = digits.slice(0, 2) + '.' + digits.slice(2, 4) + '.' + digits.slice(4);
            }
            if (formatted !== input.value) {
                input.value = formatted;
            }
            var parsedInput = digitsToIso(digits);
            if (parsedInput && parsedInput.getTime() <= today.getTime()) {
                iso = toIso(parsedInput);
            }
        });

        input.addEventListener('blur', function () {
            var parsedInput = parseIso(iso);
            input.value = parsedInput ? formatRu(parsedInput) : '';
        });

        document.addEventListener('mousedown', function (event) {
            if (!root.contains(event.target)) {
                close();
            }
        });

        if (input.form) {
            input.form.addEventListener('submit', function () {
                input.value = iso;
            });
        }
    }

    /* --------------------------------------------------------------- category */

    function initCategory(root) {
        var display = root.querySelector('[data-display]');
        var valueLabel = root.querySelector('[data-label]');
        var hidden = root.querySelector('input[name="categoryId"]');
        var popup = root.querySelector('[data-popup]');
        if (!display || !valueLabel || !hidden || !popup) {
            return null;
        }
        var emptyNote = popup.querySelector('.selector__empty');
        var allOptions = Array.prototype.slice.call(popup.querySelectorAll('.selector__option'));
        var options = allOptions.slice();
        var activeIndex = -1;

        function close() {
            popup.hidden = true;
            display.setAttribute('aria-expanded', 'false');
        }

        function paintSelection(option) {
            each(allOptions, function (item) {
                item.classList.toggle('selector__option--selected', item === option);
            });
        }

        function select(option) {
            hidden.value = option.getAttribute('data-value');
            valueLabel.textContent = option.getAttribute('data-label');
            valueLabel.classList.remove('selector__value--empty');
            paintSelection(option);
            close();
            hidden.dispatchEvent(new Event('change', {bubbles: true}));
        }

        function reset() {
            hidden.value = '';
            valueLabel.textContent = '— выберите —';
            valueLabel.classList.add('selector__value--empty');
            each(allOptions, function (item) {
                item.classList.remove('selector__option--selected');
            });
        }

        /** Rebuilds the visible option list for the given operation kind. */
        function filter(kind) {
            options = allOptions.filter(function (option) {
                return !kind || option.getAttribute('data-kind') === kind;
            });
            each(allOptions, function (option) {
                option.hidden = options.indexOf(option) < 0;
            });
            if (emptyNote) {
                emptyNote.hidden = options.length > 0;
            }
            var selected = popup.querySelector('.selector__option--selected');
            // A category of the other kind cannot stay selected.
            if (selected && options.indexOf(selected) < 0) {
                reset();
            }
            if (activeIndex >= options.length) {
                activeIndex = -1;
            }
            if (hidden.value) {
                each(options, function (option) {
                    if (option.getAttribute('data-value') === String(hidden.value)) {
                        valueLabel.textContent = option.getAttribute('data-label');
                        valueLabel.classList.remove('selector__value--empty');
                        option.classList.add('selector__option--selected');
                    }
                });
            }
        }

        function highlight(index) {
            if (!options.length) {
                return;
            }
            activeIndex = (index + options.length) % options.length;
            each(options, function (item, i) {
                item.classList.toggle('selector__option--active', i === activeIndex);
            });
            options[activeIndex].scrollIntoView({block: 'nearest'});
        }

        function open() {
            if (!options.length) {
                return;
            }
            popup.hidden = false;
            display.setAttribute('aria-expanded', 'true');
            var selected = popup.querySelector('.selector__option--selected');
            highlight(selected && options.indexOf(selected) >= 0 ? options.indexOf(selected) : 0);
        }

        display.addEventListener('click', function () {
            if (popup.hidden) {
                open();
            } else {
                close();
            }
        });

        each(allOptions, function (option) {
            option.addEventListener('click', function () {
                select(option);
            });
            option.addEventListener('mouseenter', function () {
                highlight(options.indexOf(option));
            });
        });

        document.addEventListener('mousedown', function (event) {
            if (!root.contains(event.target)) {
                close();
            }
        });

        display.addEventListener('keydown', function (event) {
            if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
                event.preventDefault();
                if (popup.hidden) {
                    open();
                } else {
                    highlight(activeIndex + (event.key === 'ArrowDown' ? 1 : -1));
                }
            } else if (event.key === 'Enter' || event.key === ' ') {
                if (!popup.hidden && activeIndex >= 0) {
                    event.preventDefault();
                    select(options[activeIndex]);
                }
            } else if (event.key === 'Escape') {
                close();
            }
        });

        // Restore the label when the form is redisplayed with a preselected value.
        var initial = root.getAttribute('data-category') || '';
        if (!initial) {
            initial = hidden.value || '';
        }
        filter(root.getAttribute('data-kind'));
        if (initial) {
            each(allOptions, function (option) {
                if (option.getAttribute('data-value') === String(initial)) {
                    valueLabel.textContent = option.getAttribute('data-label');
                    valueLabel.classList.remove('selector__value--empty');
                    option.classList.add('selector__option--selected');
                }
            });
        } else {
            valueLabel.classList.add('selector__value--empty');
        }

        return {
            filter: filter,
            reset: reset,
            close: close
        };
    }

    /* ------------------------------------------------------------- kind switch */

    function initKind(root, onChange) {
        var hidden = root.querySelector('[data-kind-input]');
        var buttons = root.querySelectorAll('[data-kind-value]');
        if (!hidden || !buttons.length) {
            return;
        }

        function paint() {
            each(buttons, function (button) {
                var active = button.getAttribute('data-kind-value') === hidden.value;
                button.classList.toggle('segmented__option--active', active);
                button.setAttribute('aria-checked', active ? 'true' : 'false');
            });
        }

        each(buttons, function (button) {
            button.addEventListener('click', function () {
                if (hidden.value === button.getAttribute('data-kind-value')) {
                    return;
                }
                hidden.value = button.getAttribute('data-kind-value');
                paint();
                if (onChange) {
                    onChange(hidden.value);
                }
            });
        });

        paint();
    }

    /* ------------------------------------------------------------ edit modal */

    /**
     * Wires the edit dialog: backdrop / Escape cancellation and focus on the amount.
     * The dialog is rendered by the server only while a record is being edited.
     */
    function initEditModal() {
        var modal = document.getElementById('edit-modal');
        if (!modal) {
            return;
        }

        function cancel() {
            window.location.href = modal.getAttribute('data-cancel-url') || window.location.href;
        }

        modal.addEventListener('click', function (event) {
            if (event.target === modal || event.target.getAttribute('data-close') === 'true') {
                cancel();
            }
        });

        document.addEventListener('keydown', function (event) {
            if (event.key === 'Escape') {
                cancel();
            }
        });

        var amount = modal.querySelector('[data-amount-input]');
        if (amount) {
            amount.focus();
            amount.select();
        }
    }

    /* ------------------------------------------------------------------ print */

    /**
     * Opens the operating system print dialog for the month summary + operations table.
     * JavaFX WebView ignores window.print(), so the desktop shell injects a bridge object;
     * in a normal browser the standard API is used as a fallback.
     */
    function initPrint() {
        each(document.querySelectorAll('[data-print]'), function (button) {
            button.addEventListener('click', function () {
                var bridge = window.desktopBridge;
                if (bridge && typeof bridge.print === 'function') {
                    // The bridge call is synchronous: the Java print dialog runs inside it.
                    // The print-mode class hides page chrome only for the duration of that call.
                    document.body.classList.add('print-mode');
                    try {
                        bridge.print();
                    } finally {
                        document.body.classList.remove('print-mode');
                    }
                } else if (typeof window.print === 'function') {
                    window.print();
                }
            });
        });
    }

    /* --------------------------------------------------------------- bootstrap */

    document.addEventListener('DOMContentLoaded', function () {
        // Amount fields: the creation form and the edit modal.
        each(document.querySelectorAll('[data-amount-input]'), initAmount);

        // Date pickers: each root owns its input and its popup.
        each(document.querySelectorAll('[data-datepicker]'), initDate);

        // Category selectors + kind switches, paired by data-kind-scope.
        var categories = {};
        each(document.querySelectorAll('[data-selector]'), function (root) {
            var scope = root.getAttribute('data-kind-scope') || 'default';
            categories[scope] = initCategory(root);
        });

        each(document.querySelectorAll('[data-kind-switch]'), function (root) {
            var scope = root.getAttribute('data-kind-scope') || 'default';
            initKind(root, function (kind) {
                var selector = categories[scope];
                if (selector) {
                    selector.close();
                    selector.filter(kind);
                }
            });
        });

        initEditModal();
        initPrint();
    });
})();
