document.addEventListener('DOMContentLoaded', function () {
	const form = document.getElementById('regForm');
	const nameInput = document.getElementById('name');
	const branchInput = document.getElementById('branch');
	const nameError = document.getElementById('nameError');
	const branchError = document.getElementById('branchError');

	function showError(input, messageEl, message) {
		input.classList.add('error');
		messageEl.textContent = message;
	}

	function clearError(input, messageEl) {
		input.classList.remove('error');
		messageEl.textContent = '';
	}

	// Clear error while typing
	[nameInput, branchInput].forEach(input => {
		input.addEventListener('input', () => {
			const el = input.id === 'name' ? nameError : branchError;
			if (input.value.trim() !== '') clearError(input, el);
		});
	});

	form.addEventListener('submit', function (e) {
		e.preventDefault();
		let valid = true;

		if (nameInput.value.trim() === '') {
			showError(nameInput, nameError, 'Please enter your full name');
			valid = false;
		} else {
			clearError(nameInput, nameError);
		}

		if (branchInput.value.trim() === '') {
			showError(branchInput, branchError, 'Please enter your branch');
			valid = false;
		} else {
			clearError(branchInput, branchError);
		}

		if (valid) {
			// Submit to backend
			const payload = { name: nameInput.value.trim(), branch: branchInput.value.trim() };
			fetch('/api/students', {
				method: 'POST',
				headers: { 'Content-Type': 'application/json' },
				body: JSON.stringify(payload)
			}).then(r => {
				if (!r.ok) throw new Error('Failed to submit: ' + r.status);
				return r.json();
			}).then(created => {
				form.reset();
				clearError(nameInput, nameError);
				clearError(branchInput, branchError);
				// refresh list
				loadStudents();
			}).catch(err => {
				alert('Submit failed: ' + err.message);
			});
		}
	});
});

// Fetch and display students from backend
function loadStudents() {
	const container = document.getElementById('studentsList');
	container.innerHTML = '<p class="empty">Loading...</p>';
	fetch('/api/students').then(r => {
		if (!r.ok) throw new Error('HTTP ' + r.status);
		return r.json();
	}).then(list => {
		if (!Array.isArray(list) || list.length === 0) {
			container.innerHTML = '<p class="empty">No entries yet.</p>';
			return;
		}
		const table = document.createElement('table');
		const thead = document.createElement('thead');
		const trh = document.createElement('tr');
		['ID','Name','Branch'].forEach(h => { const th = document.createElement('th'); th.textContent = h; trh.appendChild(th); });
		thead.appendChild(trh); table.appendChild(thead);
		const tbody = document.createElement('tbody');
		list.forEach(s => {
			const tr = document.createElement('tr');
			const td1 = document.createElement('td'); td1.textContent = s.id; tr.appendChild(td1);
			const td2 = document.createElement('td'); td2.textContent = s.name; tr.appendChild(td2);
			const td3 = document.createElement('td'); td3.textContent = s.branch; tr.appendChild(td3);
			tbody.appendChild(tr);
		});
		table.appendChild(tbody);
		container.innerHTML = '';
		container.appendChild(table);
	}).catch(err => {
		container.innerHTML = '<p class="empty">Failed to load: ' + err.message + '</p>';
	});
}

// call initially
document.addEventListener('DOMContentLoaded', () => loadStudents());