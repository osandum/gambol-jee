(function () {
    'use strict';

    // Names in the address, so that a view can be bookmarked and found again with the back button
    var VIEWS = {liste: 'list', uge: 'dayGridWeek', 'm\u00e5ned': 'dayGridMonth'};

    var params = new URLSearchParams(window.location.search);
    var club = params.get('club');
    var status = document.getElementById('status');

    function get(path) {
        return fetch(path, {headers: {Accept: 'application/json'}}).then(function (response) {
            if (!response.ok)
                throw new Error(path + ': ' + response.status);
            return response.json();
        });
    }

    function games(side) {
        return {
            className: side,
            events: function (range, success, failure) {
                var query = new URLSearchParams({start: range.startStr.slice(0, 10), end: range.endStr.slice(0, 10), max: 500});
                query.set(side, club);
                get('rs/events?' + query).then(success, failure);
            }
        };
    }

    function element(tag, className, text) {
        var res = document.createElement(tag);
        res.className = className;
        if (text !== undefined && text !== null)
            res.textContent = text;
        return res;
    }

    function team(name, score, otherScore) {
        var res = element('span', score > otherScore ? 'team winner' : 'team');
        res.append(element('span', 'name', name), ' ', element('span', 'score', score));
        return res;
    }

    function game(arg) {
        var g = arg.event.extendedProps;
        var inList = arg.view.type.startsWith('list');
        // Week and month have a link around each game already
        var res = element(inList && arg.event.url ? 'a' : 'span', 'game');
        if (res.tagName === 'A')
            res.href = arg.event.url;
        var head = element('span', 'head');
        // The list view has the time in a column of its own
        if (arg.timeText && !inList)
            head.append(element('span', 'time', arg.timeText), ' ');
        head.append(element('span', 'series', g.series));
        res.append(head, ' ', team(g.home, g.homeScore, g.awayScore), ' ', team(g.away, g.awayScore, g.homeScore));
        if (g.note)
            res.append(' ', element('span', 'note', g.note));
        return {domNodes: [res]};
    }

    if (!club) {
        status.textContent = 'V\u00e6lg en klub under \u201dAlle klubber\u201d for at se dens kampe.';
        return;
    }

    get('rs/club/' + encodeURIComponent(club)).then(function (data) {
        document.title = data.name + ' \u2013 kampkalender';
        document.getElementById('club').textContent = data.name;
    }, function () {
        document.getElementById('club').textContent = 'Ukendt klub';
    });

    var failed = false;
    var loading = false;
    var narrow = window.matchMedia('(max-width: 700px)').matches;

    var calendar = new FullCalendar.Calendar(document.getElementById('calendar'), {
        locale: 'da',
        firstDay: 1,
        weekNumbers: true,
        weekNumberCalculation: 'ISO',
        weekNumberContent: function (week) {
            return 'Uge ' + week.num;
        },
        height: 'auto',
        initialView: VIEWS[params.get('visning')] || (narrow ? 'list' : 'dayGridWeek'),
        initialDate: /^\d{4}-\d{2}-\d{2}$/.test(params.get('dato')) ? params.get('dato') : undefined,
        headerToolbar: {left: 'prev,next today', center: 'title', right: 'list,dayGridWeek,dayGridMonth'},
        buttonText: {today: 'I dag'},
        buttonHints: {prev: 'Forrige', next: 'N\u00e6ste', today: 'I dag'},
        views: {
            list: {
                type: 'list',
                duration: {weeks: 4},
                dateAlignment: 'week',
                buttonText: 'Liste',
                listDayFormat: {weekday: 'long', day: 'numeric', month: 'long'},
                listDaySideFormat: false
            },
            dayGridWeek: {buttonText: 'Uge', dayHeaderFormat: {weekday: 'short', day: 'numeric', month: 'numeric'}},
            dayGridMonth: {buttonText: 'M\u00e5ned', fixedWeekCount: false}
        },
        noEventsContent: '',
        displayEventEnd: false,
        eventDisplay: 'block',
        eventTimeFormat: {hour: '2-digit', minute: '2-digit', hour12: false},
        eventSources: [games('home'), games('away')],
        eventContent: game,
        datesSet: function (range) {
            var visning = Object.keys(VIEWS).find(function (name) {
                return VIEWS[name] === range.view.type;
            });
            params.set('visning', visning);
            // Not toISOString(): that would be in UTC, and so the day before
            params.set('dato', FullCalendar.formatDate(range.view.calendar.getDate(), {locale: 'sv', year: 'numeric', month: '2-digit', day: '2-digit'}));
            window.history.replaceState(null, '', '?' + params);
        },
        loading: function (isLoading) {
            loading = isLoading;
            if (isLoading)
                failed = false;
            showStatus();
        },
        eventSourceFailure: function () {
            failed = true;
            showStatus();
        },
        eventsSet: showStatus
    });

    function showStatus() {
        if (failed)
            status.textContent = 'Kampene kunne ikke hentes. Genindl\u00e6s siden for at pr\u00f8ve igen.';
        else if (loading)
            status.textContent = 'Henter kampe\u2026';
        else
            status.textContent = calendar.getEvents().length ? '' : 'Ingen kampe i denne periode.';
    }

    calendar.render();
})();
