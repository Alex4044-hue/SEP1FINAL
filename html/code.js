// ============================
// Progress Bar
// ============================
let points = 2000;
let total = 6000;

// Make sure pointCount and progress exist
const pointCountEl = document.getElementById("pointCount");
const progressEl = document.getElementById("progress");

if(pointCountEl) pointCountEl.innerText = `${points} / ${total}`;

function updateBar() {
  if(progressEl) {
    let percent = (points / total) * 100;
    progressEl.style.width = percent + "%";
  }
}
updateBar();

function loadJson(path, containerId, renderItem) {
  const container = document.getElementById(containerId);
  if(!container) return;

  fetch(path)
    .then(res => {
      if(!res.ok) throw new Error(`HTTP error! status: ${res.status}`);
      return res.json();
    })
    .then(data => {
      let items = data.tasks || data.trades || [];
      if(items.length === 0) {
        const fallback = document.createElement('div');
        fallback.className = 'task-box';
        fallback.innerText = 'No items found.';
        container.appendChild(fallback);
        return;
      }
      items.forEach(item => {
        const el = renderItem(item);
        container.appendChild(el);
      });
    })
    .catch(err => {
      console.error(`Error loading ${path}:`, err);
      const fallback = document.createElement('div');
      fallback.className = 'task-box';
      fallback.innerText = 'Failed to load data.';
      container.appendChild(fallback);
    });
}
// Green Tasks
loadJson('data/greentasks.json', 'greenTasksContainer', task => {
  const div = document.createElement('div');
  div.className = 'task-box';
  div.innerHTML = `${task.description}<br>+${task.reward}`;
  return div;
});

// Personal Tasks
loadJson('data/tasks.json', 'personalTasksContainer', task => {
  const div = document.createElement('div');
  div.className = 'task-box';
  div.innerHTML = `${task.description}<br>+${task.reward}`;
  return div;
});

// Trades
loadJson('data/trades.json', 'tradesContainer', trade => {
  const div = document.createElement('div');
  div.className = 'trade-box';
  div.innerHTML = `${trade.description}<br><i><b>Price: ${trade.price}</b></i><br><i><b>From: ${trade.user.name}</b></i>`;
  return div;
});
