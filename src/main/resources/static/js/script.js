// Basic helpers for forms and navigation
(function () {
  function qs(sel, ctx) { return (ctx || document).querySelector(sel); }
  function qsa(sel, ctx) { return Array.from((ctx || document).querySelectorAll(sel)); }

  // Confirm before logout links
  qsa('a[href="/logout"]').forEach(function (a) {
    a.addEventListener('click', function (e) {
      if (!confirm('Are you sure you want to logout?')) {
        e.preventDefault();
      }
    });
  });

  // Set min date to today and default time to next half-hour if present
  var dateInput = qs('input[type="date"]');
  var timeInput = qs('input[type="time"]');
  if (dateInput) {
    var today = new Date();
    var yyyy = today.getFullYear();
    var mm = String(today.getMonth() + 1).padStart(2, '0');
    var dd = String(today.getDate()).padStart(2, '0');
    dateInput.min = yyyy + '-' + mm + '-' + dd;
  }
  if (timeInput) {
    var now = new Date();
    var mins = now.getMinutes();
    var rounded = (Math.ceil(mins / 30) * 30) % 60;
    now.setMinutes(rounded);
    now.setSeconds(0);
    var hh = String(now.getHours()).padStart(2, '0');
    var m2 = String(now.getMinutes()).padStart(2, '0');
    timeInput.value = hh + ':' + m2;
  }
})();
