// ==========================================
// Content Guard - Popup Script
// Manages the extension popup UI (site management, stats, tabs)
// ==========================================

// ---- Tab switching ----

document.querySelectorAll('.tab').forEach((tab) => {
  tab.addEventListener('click', () => {
    document.querySelectorAll('.tab').forEach((t) => t.classList.remove('active'));
    document.querySelectorAll('.tab-content').forEach((tc) => tc.classList.remove('active'));
    tab.classList.add('active');
    document.getElementById(`tab-${tab.dataset.tab}`).classList.add('active');
  });
});

// ---- Load state ----

async function loadState() {
  const state = await chrome.runtime.sendMessage({ type: 'GET_STATE' });

  // Update status banner
  const banner = document.getElementById('statusBanner');
  const statusText = document.getElementById('statusText');
  if (state.isLockedOut) {
    banner.className = 'status-banner locked';
    const mins = Math.ceil(state.lockoutRemaining / 60000);
    statusText.textContent = `Locked - ${mins} min remaining`;
    banner.querySelector('span:first-child').textContent = '\u{1F534}';
  } else {
    banner.className = 'status-banner active';
    statusText.textContent = 'Protection Active';
    banner.querySelector('span:first-child').textContent = '\u{1F7E2}';
  }

  // Update stats
  document.getElementById('statBlocked').textContent = state.blockedSites.length;
  document.getElementById('statFailed').textContent = state.failedAttempts;

  // Update site list
  renderSiteList(state.blockedSites);
}

function renderSiteList(sites) {
  const list = document.getElementById('siteList');
  const emptyState = document.getElementById('emptyState');
  const countEl = document.getElementById('siteCount');

  countEl.textContent = sites.length;

  if (sites.length === 0) {
    list.innerHTML = '';
    emptyState.style.display = 'block';
    return;
  }

  emptyState.style.display = 'none';
  list.innerHTML = sites.map((site) => {
    const addedDate = new Date(site.addedAt);
    const daysSinceAdded = Math.floor((Date.now() - site.addedAt) / (24 * 60 * 60 * 1000));
    const canRemove = daysSinceAdded >= 30;
    const daysLeft = 30 - daysSinceAdded;

    return `
      <li class="site-item">
        <div>
          <div class="domain">${escapeHtml(site.url)}</div>
          <div class="meta">
            Added ${addedDate.toLocaleDateString()} &bull;
            ${canRemove
              ? '<span style="color: var(--success);">Can be removed</span>'
              : `<span>${daysLeft} days until removable</span>`}
          </div>
        </div>
        <button class="remove-btn" data-url="${escapeHtml(site.url)}" ${canRemove ? '' : 'disabled'} title="${canRemove ? 'Remove site' : `Can remove in ${daysLeft} days`}">
          &times;
        </button>
      </li>
    `;
  }).join('');

  // Attach remove handlers
  list.querySelectorAll('.remove-btn:not([disabled])').forEach((btn) => {
    btn.addEventListener('click', async () => {
      const url = btn.dataset.url;
      const response = await chrome.runtime.sendMessage({ type: 'REMOVE_SITE', siteUrl: url });
      if (response.success) {
        showStatus('Site removed successfully.', 'success');
        loadState();
      } else {
        showStatus(response.error, 'error');
      }
    });
  });
}

function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = str;
  return div.innerHTML;
}

// ---- Add site ----

document.getElementById('addSiteBtn').addEventListener('click', addSite);
document.getElementById('newSiteInput').addEventListener('keydown', (e) => {
  if (e.key === 'Enter') addSite();
});

async function addSite() {
  const input = document.getElementById('newSiteInput');
  const siteUrl = input.value.trim();

  if (!siteUrl) {
    showStatus('Please enter a domain name.', 'error');
    return;
  }

  const response = await chrome.runtime.sendMessage({ type: 'ADD_SITE', siteUrl });

  if (response.success) {
    showStatus(`${siteUrl} added to block list!`, 'success');
    input.value = '';
    loadState();
  } else {
    showStatus(response.error, 'error');
  }
}

function showStatus(msg, type) {
  const el = document.getElementById('siteStatus');
  el.textContent = msg;
  el.className = `status-msg ${type}`;
  setTimeout(() => {
    el.className = 'status-msg';
  }, 4000);
}

// ---- Init ----

loadState();
