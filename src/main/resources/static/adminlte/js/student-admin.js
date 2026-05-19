(function () {
  const NAV_ITEMS = [
    { key: 'dashboard', label: 'Dashboard', href: '/adminlte/index.html', icon: 'bi-speedometer2' },
    { key: 'students', label: 'Students', href: '/adminlte/index.html#students', icon: 'bi-people-fill', group: 'qlsv' },
    { key: 'student-classes', label: 'Student Classes', href: '/adminlte/index.html#student-classes', icon: 'bi-journal-bookmark-fill', group: 'qlsv' },
    { key: 'student-class-sections', label: 'Student Class Sections', href: '/adminlte/index.html#student-class-sections', icon: 'bi-diagram-3-fill', group: 'qlsv' },
    { key: 'advisor-class-sections', label: 'Advisor Class Sections', href: '/adminlte/index.html#advisor-class-sections', icon: 'bi-person-badge-fill', group: 'qlsv' },
    { key: 'student-status', label: 'Student Status', href: '/adminlte/index.html#student-status', icon: 'bi-clipboard2-pulse-fill', group: 'qlsv' }
  ];

  function escapeHtml(value) {
    return String(value ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function asQuery(params) {
    const query = new URLSearchParams();
    Object.entries(params || {}).forEach(([key, value]) => {
      if (value !== null && value !== undefined && value !== '') {
        query.set(key, value);
      }
    });
    const text = query.toString();
    return text ? `?${text}` : '';
  }

  async function apiFetch(url, options) {
    const response = await fetch(url, options);
    const contentType = response.headers.get('content-type') || '';
    const text = response.status === 204 ? '' : await response.text();
    let payload = text;

    if (text && contentType.includes('application/json')) {
      payload = JSON.parse(text);
    }

    if (!response.ok) {
      let message = `Request failed: ${response.status}`;
      if (payload && typeof payload === 'object') {
        message = payload.message || payload.error || JSON.stringify(payload);
      } else if (text) {
        message = text;
      }
      throw new Error(message);
    }

    return payload;
  }

  async function fetchCollection(url, params) {
    const data = await apiFetch(`${url}${asQuery(params)}`);
    if (Array.isArray(data)) {
      return data;
    }
    if (data && Array.isArray(data.content)) {
      return data.content;
    }
    return [];
  }

  function formatDate(value) {
    if (!value) return '';
    return String(value).slice(0, 10);
  }

  function formatDateTime(value) {
    if (!value) return '';
    return String(value).replace('T', ' ').slice(0, 16);
  }

  function yesNo(value) {
    return value ? 'Active' : 'Inactive';
  }

  function boolBadge(value) {
    return `<span class="badge ${value ? 'text-bg-success' : 'text-bg-secondary'}">${yesNo(value)}</span>`;
  }

  function ensureOverlays() {
    if (!document.getElementById('toastStack')) {
      const toast = document.createElement('div');
      toast.id = 'toastStack';
      toast.className = 'toast-stack';
      document.body.appendChild(toast);
    }

    if (!document.getElementById('globalModal')) {
      const modal = document.createElement('div');
      modal.id = 'globalModal';
      modal.className = 'modal-shell';
      modal.hidden = true;
      modal.innerHTML = `
        <div class="modal-backdrop" data-modal-close="true"></div>
        <div class="modal-card">
          <div class="modal-header d-flex align-items-center justify-content-between">
            <div>
              <h5 class="modal-title mb-0" id="globalModalTitle"></h5>
              <small class="text-secondary" id="globalModalSubtitle"></small>
            </div>
            <button type="button" class="btn btn-outline-secondary btn-sm" data-modal-close="true">Close</button>
          </div>
          <div class="modal-body" id="globalModalBody"></div>
          <div class="modal-footer justify-content-between">
            <small class="text-secondary" id="globalModalFooterNote"></small>
            <div class="d-flex gap-2">
              <button type="button" class="btn btn-outline-secondary" data-modal-close="true">Cancel</button>
              <button type="button" class="btn btn-primary" id="globalModalSubmit">Save</button>
            </div>
          </div>
        </div>
      `;
      document.body.appendChild(modal);
      modal.addEventListener('click', (event) => {
        if (event.target.closest('[data-modal-close="true"]')) {
          closeModal();
        }
      });
      document.addEventListener('keydown', (event) => {
        if (event.key === 'Escape' && !modal.hidden) {
          closeModal();
        }
      });
    }
  }

  function showToast(title, message, type = 'success') {
    ensureOverlays();
    const stack = document.getElementById('toastStack');
    const node = document.createElement('div');
    node.className = `toast-card ${type}`;
    node.innerHTML = `
      <div class="toast-title">${escapeHtml(title)}</div>
      <div>${escapeHtml(message)}</div>
    `;
    stack.appendChild(node);
    setTimeout(() => node.remove(), 3600);
  }

  function closeModal() {
    const modal = document.getElementById('globalModal');
    const submit = document.getElementById('globalModalSubmit');
    const body = document.getElementById('globalModalBody');
    const note = document.getElementById('globalModalFooterNote');
    if (!modal) return;
    modal.hidden = true;
    body.innerHTML = '';
    note.textContent = '';
    submit.onclick = null;
    submit.hidden = false;
  }

  function renderField(field) {
    const full = field.full ? 'full' : '';
    if (field.type === 'checkbox') {
      return `
        <div class="modal-field ${full}">
          <label class="d-flex align-items-center gap-2 mt-4">
            <input type="checkbox" name="${escapeHtml(field.name)}" ${field.value ? 'checked' : ''} />
            <span>${escapeHtml(field.label)}</span>
          </label>
        </div>
      `;
    }

    if (field.type === 'select') {
      const options = (field.options || []).map((option) => {
        const selected = String(option.value ?? '') === String(field.value ?? '') ? 'selected' : '';
        return `<option value="${escapeHtml(option.value)}" ${selected}>${escapeHtml(option.label)}</option>`;
      }).join('');

      return `
        <div class="modal-field ${full}">
          <label for="field-${escapeHtml(field.name)}">${escapeHtml(field.label)}</label>
          <select id="field-${escapeHtml(field.name)}" name="${escapeHtml(field.name)}" class="form-select">
            ${options}
          </select>
        </div>
      `;
    }

    const control = field.type === 'textarea'
      ? `<textarea id="field-${escapeHtml(field.name)}" name="${escapeHtml(field.name)}" class="form-control" placeholder="${escapeHtml(field.placeholder || '')}">${escapeHtml(field.value || '')}</textarea>`
      : `<input id="field-${escapeHtml(field.name)}" name="${escapeHtml(field.name)}" class="form-control" type="${escapeHtml(field.type || 'text')}" value="${escapeHtml(field.value || '')}" placeholder="${escapeHtml(field.placeholder || '')}" ${field.required ? 'required' : ''} />`;

    return `
      <div class="modal-field ${full}">
        <label for="field-${escapeHtml(field.name)}">${escapeHtml(field.label)}</label>
        ${control}
      </div>
    `;
  }

  function collectFieldValues(form, fields) {
    const values = {};
    fields.forEach((field) => {
      const control = form.elements[field.name];
      if (!control) {
        values[field.name] = null;
        return;
      }
      if (field.type === 'checkbox') {
        values[field.name] = control.checked;
        return;
      }
      const raw = (control.value || '').trim();
      if (!raw) {
        values[field.name] = null;
      } else if (field.type === 'number') {
        values[field.name] = Number(raw);
      } else {
        values[field.name] = raw;
      }
    });
    return values;
  }

  function openFormModal(options) {
    ensureOverlays();
    const modal = document.getElementById('globalModal');
    const title = document.getElementById('globalModalTitle');
    const subtitle = document.getElementById('globalModalSubtitle');
    const body = document.getElementById('globalModalBody');
    const submit = document.getElementById('globalModalSubmit');
    const note = document.getElementById('globalModalFooterNote');

    title.textContent = options.title || '';
    subtitle.textContent = options.subtitle || '';
    note.textContent = options.note || '';
    body.innerHTML = `<form id="globalModalForm"><div class="modal-form-grid">${(options.fields || []).map(renderField).join('')}</div></form>`;
    submit.textContent = options.submitText || 'Save';
    submit.hidden = false;
    submit.onclick = async () => {
      const form = document.getElementById('globalModalForm');
      if (!form.reportValidity()) {
        return;
      }
      submit.disabled = true;
      try {
        const values = collectFieldValues(form, options.fields || []);
        await options.onSubmit(values);
        closeModal();
      } catch (error) {
        showToast('Action failed', error.message, 'error');
      } finally {
        submit.disabled = false;
      }
    };
    modal.hidden = false;
  }

  function openDetailModal(options) {
    ensureOverlays();
    const modal = document.getElementById('globalModal');
    const title = document.getElementById('globalModalTitle');
    const subtitle = document.getElementById('globalModalSubtitle');
    const body = document.getElementById('globalModalBody');
    const submit = document.getElementById('globalModalSubmit');
    const note = document.getElementById('globalModalFooterNote');

    title.textContent = options.title || '';
    subtitle.textContent = options.subtitle || '';
    note.textContent = '';
    submit.hidden = true;
    body.innerHTML = `
      <div class="detail-grid">
        ${(options.fields || []).map((field) => `
          <div class="detail-item ${field.full ? 'full' : ''}">
            <div class="label">${escapeHtml(field.label)}</div>
            <div class="value">${escapeHtml(field.value ?? '-')}</div>
          </div>
        `).join('')}
      </div>
    `;
    modal.hidden = false;
  }

  function renderPagination(container, totalItems, state, onChange) {
    if (!container) return;
    const pageCount = Math.max(1, Math.ceil(totalItems / state.pageSize));
    if (state.page > pageCount) {
      state.page = pageCount;
    }

    const start = totalItems === 0 ? 0 : (state.page - 1) * state.pageSize + 1;
    const end = Math.min(totalItems, state.page * state.pageSize);
    const buttons = [];

    const pushButton = (label, page, disabled = false, active = false) => {
      buttons.push(`
        <button type="button" class="btn btn-sm ${active ? 'btn-primary' : 'btn-outline-secondary'}" data-page="${page}" ${disabled ? 'disabled' : ''}>
          ${label}
        </button>
      `);
    };

    pushButton('Prev', state.page - 1, state.page <= 1);
    for (let page = 1; page <= pageCount; page += 1) {
      if (pageCount <= 7 || page === 1 || page === pageCount || Math.abs(page - state.page) <= 1) {
        pushButton(page, page, false, page === state.page);
      } else if (Math.abs(page - state.page) === 2) {
        buttons.push('<span class="btn btn-sm btn-link disabled">...</span>');
      }
    }
    pushButton('Next', state.page + 1, state.page >= pageCount);

    container.innerHTML = `
      <div class="summary">Showing ${start}-${end} of ${totalItems}</div>
      <div class="pagination-controls">${buttons.join('')}</div>
    `;

    container.querySelectorAll('[data-page]').forEach((button) => {
      button.addEventListener('click', () => {
        const nextPage = Number(button.dataset.page);
        if (!Number.isNaN(nextPage) && nextPage >= 1 && nextPage <= pageCount) {
          state.page = nextPage;
          onChange();
        }
      });
    });
  }

  function renderSidebar(currentKey) {
    const container = document.getElementById('sidebarNav');
    if (!container) return;
    container.setAttribute('data-lte-toggle', 'treeview');
    container.setAttribute('data-accordion', 'false');

    const dashboard = NAV_ITEMS.find((item) => item.key === 'dashboard');
    const qlItems = NAV_ITEMS.filter((item) => item.group === 'qlsv');
    const qlActive = qlItems.some((item) => item.key === currentKey);

    const linkHtml = (item, nested) => `
      <li class="nav-item">
        <a href="${item.href}" class="nav-link ${item.key === currentKey ? 'active' : ''}">
          <i class="nav-icon bi ${nested ? 'bi-circle' : item.icon}"></i>
          <p>${escapeHtml(item.label)}</p>
        </a>
      </li>
    `;

    container.innerHTML = `
      ${dashboard ? linkHtml(dashboard, false) : ''}
      <li class="nav-item ${qlActive ? 'menu-open' : ''}">
        <a href="/adminlte/index.html#students" class="nav-link ${qlActive && !currentKey ? 'active' : ''}">
          <i class="nav-icon bi bi-people-fill"></i>
          <p>
            QL sinh vien
            <i class="nav-arrow bi bi-chevron-right"></i>
          </p>
        </a>
        <ul class="nav nav-treeview">
          ${qlItems.map((item) => linkHtml(item, true)).join('')}
        </ul>
      </li>
    `;
  }

  function mountChrome(config) {
    document.getElementById('pageTitle').textContent = config.title;
    document.getElementById('pageSubtitle').textContent = config.subtitle || '';
    document.getElementById('breadcrumbCurrent').textContent = config.breadcrumb || config.title;
    renderSidebar(config.pageKey);
  }

  function setLoading(show) {
    const loading = document.getElementById('pageLoading');
    if (!loading) return;
    loading.hidden = !show;
  }

  async function initTableModule(config) {
    ensureOverlays();
    mountChrome(config.chrome);

    const state = {
      items: [],
      page: 1,
      pageSize: config.pageSize || 10,
      dependencies: {},
      visibleItems: []
    };

    const tbody = document.getElementById(config.tableBodyId);
    const pagination = document.getElementById(config.paginationId);
    const filters = config.filters || [];

    function readFilters() {
      const values = {};
      filters.forEach((filter) => {
        const node = document.getElementById(filter.id);
        values[filter.id] = node ? node.value : '';
      });
      return values;
    }

    function render() {
      const filterValues = readFilters();
      const filtered = state.items.filter((item) => config.matches(item, filterValues, state));
      const start = (state.page - 1) * state.pageSize;
      state.visibleItems = filtered.slice(start, start + state.pageSize);

      if (!state.visibleItems.length) {
        tbody.innerHTML = `
          <tr>
            <td colspan="${config.emptyColspan}">
              <div class="empty-state">
                <div class="empty-icon"><i class="bi bi-inbox"></i></div>
                <div class="fw-semibold">No records found</div>
                <div>Adjust the filters or create a new record.</div>
              </div>
            </td>
          </tr>
        `;
      } else {
        tbody.innerHTML = state.visibleItems.map((item) => {
          const actionButtons = (config.actions || []).map((action) => `
            <button type="button" class="btn btn-sm ${action.className}" data-action="${action.key}" data-id="${item.id}">
              <i class="bi ${action.icon}"></i>
            </button>
          `).join(' ');

          return `
            <tr>
              ${config.renderRow(item, state)}
              <td class="actions">${actionButtons}</td>
            </tr>
          `;
        }).join('');
      }

      renderPagination(pagination, filtered.length, state, render);
    }

    async function refresh() {
      setLoading(true);
      try {
        state.dependencies = config.loadDependencies ? await config.loadDependencies() : {};
        state.items = await config.loadData(state.dependencies);
        state.page = 1;
        render();
      } catch (error) {
        showToast('Load failed', error.message, 'error');
      } finally {
        setLoading(false);
      }
    }

    filters.forEach((filter) => {
      const node = document.getElementById(filter.id);
      if (!node) return;
      node.addEventListener(filter.event || 'input', () => {
        state.page = 1;
        render();
      });
    });

    if (config.reloadButtonId) {
      const reloadBtn = document.getElementById(config.reloadButtonId);
      if (reloadBtn) {
        reloadBtn.addEventListener('click', refresh);
      }
    }

    if (config.addButtonId) {
      const addBtn = document.getElementById(config.addButtonId);
      if (addBtn) {
        addBtn.addEventListener('click', () => config.onAdd({ state, refresh, dependencies: state.dependencies }));
      }
    }

    tbody.addEventListener('click', async (event) => {
      const button = event.target.closest('[data-action]');
      if (!button) return;
      const item = state.visibleItems.find((row) => row.id === button.dataset.id);
      if (!item) return;
      const action = (config.actions || []).find((entry) => entry.key === button.dataset.action);
      if (!action) return;
      await action.handler(item, { state, refresh, dependencies: state.dependencies });
    });

    await refresh();
    return { refresh, state };
  }

  function confirmDelete(message) {
    return window.confirm(message || 'Delete this record?');
  }

  function toggleSidebar() {
    document.body.classList.toggle('sidebar-collapse');
  }

  function applyEmbedMode() {
    const params = new URLSearchParams(window.location.search);
    if (params.get('embed') !== '1') {
      return;
    }
    document.documentElement.classList.add('qlsv-embed');
    if (document.body) {
      document.body.classList.add('qlsv-embed');
    }
  }

  function bindShell() {
    applyEmbedMode();
    const toggle = document.getElementById('sidebarToggle');
    if (toggle) {
      toggle.addEventListener('click', (event) => {
        event.preventDefault();
        toggleSidebar();
      });
    }
  }

  window.StudentAdmin = {
    NAV_ITEMS,
    apiFetch,
    fetchCollection,
    formatDate,
    formatDateTime,
    boolBadge,
    yesNo,
    escapeHtml,
    showToast,
    openFormModal,
    openDetailModal,
    closeModal,
    mountChrome,
    initTableModule,
    confirmDelete,
    bindShell,
    setLoading
  };
})();
