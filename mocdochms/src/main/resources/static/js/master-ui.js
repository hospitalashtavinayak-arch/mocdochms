(function () {
	'use strict';

	function debounce(callback, delay) {
		var timer = null;
		return function () {
			var args = arguments;
			window.clearTimeout(timer);
			timer = window.setTimeout(function () {
				callback.apply(null, args);
			}, delay);
		};
	}

	function appendField(params, element) {
		if (!element || !element.name || element.disabled) {
			return;
		}
		if ((element.type === 'checkbox' || element.type === 'radio') && !element.checked) {
			return;
		}
		params.append(element.name, element.value);
	}

	function collectParams(trigger) {
		var params = new URLSearchParams();
		appendField(params, trigger);

		var includeSelector = trigger.getAttribute('hx-include');
		if (includeSelector) {
			document.querySelectorAll(includeSelector).forEach(function (element) {
				appendField(params, element);
			});
		}

		var toolbar = trigger.closest('.toolbar');
		if (toolbar) {
			toolbar.querySelectorAll('input[name], select[name], textarea[name]').forEach(function (element) {
				appendField(params, element);
			});
		}

		return params;
	}

	function resolveUrl(trigger) {
		var url = trigger.getAttribute('hx-get');
		var params = collectParams(trigger);
		var query = params.toString();
		if (!query) {
			return url;
		}
		return url + (url.indexOf('?') === -1 ? '?' : '&') + query;
	}

	function swap(target, html) {
		if (!target) {
			return;
		}
		target.innerHTML = html;
	}

	function loadFragment(trigger) {
		var target = document.querySelector(trigger.getAttribute('hx-target'));
		if (!target) {
			return;
		}
		fetch(resolveUrl(trigger), {
			headers: {
				'X-Requested-With': 'XMLHttpRequest'
			}
		})
			.then(function (response) {
				if (!response.ok) {
					throw new Error('Request failed: ' + response.status);
				}
				return response.text();
			})
			.then(function (html) {
				swap(target, html);
			})
			.catch(function (error) {
				swap(target, '<div class="alert error">' + error.message + '</div>');
			});
	}

	var delayedLoad = debounce(loadFragment, 300);

	document.addEventListener('click', function (event) {
		var trigger = event.target.closest('[hx-get]');
		if (!trigger || trigger.matches('input, select, textarea')) {
			return;
		}
		event.preventDefault();
		loadFragment(trigger);
	});

	document.addEventListener('input', function (event) {
		var trigger = event.target.closest('[hx-get][hx-trigger*="input"]');
		if (trigger) {
			delayedLoad(trigger);
		}
	});

	document.addEventListener('change', function (event) {
		var trigger = event.target.closest('[hx-get][hx-trigger*="change"]');
		if (trigger) {
			loadFragment(trigger);
		}
	});
})();
