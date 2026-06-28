// ============================================================
// Content Guard - Challenge Page Logic
// 3 Puzzles -> 3 Confirmation Questions -> Access or Lockout
// ============================================================

const params = new URLSearchParams(window.location.search);
const targetUrl = params.get('target');
const targetDomain = params.get('domain');

let currentPuzzle = 0;
let currentConfirm = 0;
let puzzles = [];
let failedPuzzleAttempts = 0;
const MAX_PUZZLE_FAILURES = 3; // total wrong answers allowed across all puzzles

// ---- Puzzle Generation ----

function generateMathPuzzle() {
  const types = ['add', 'subtract', 'multiply', 'sequence', 'wordMath'];
  const type = types[Math.floor(Math.random() * types.length)];

  switch (type) {
    case 'add': {
      const a = rand(12, 99);
      const b = rand(12, 99);
      return { question: `What is ${a} + ${b}?`, answer: String(a + b) };
    }
    case 'subtract': {
      const a = rand(50, 150);
      const b = rand(10, a - 1);
      return { question: `What is ${a} - ${b}?`, answer: String(a - b) };
    }
    case 'multiply': {
      const a = rand(3, 15);
      const b = rand(3, 12);
      return { question: `What is ${a} x ${b}?`, answer: String(a * b) };
    }
    case 'sequence': {
      const start = rand(2, 10);
      const step = rand(2, 7);
      const seq = [start, start + step, start + 2 * step, start + 3 * step];
      const answer = start + 4 * step;
      return {
        question: `What comes next? ${seq.join(', ')}, ?`,
        answer: String(answer)
      };
    }
    case 'wordMath': {
      const wordNums = [
        ['twelve', 12], ['fifteen', 15], ['twenty', 20],
        ['thirteen', 13], ['eighteen', 18], ['sixteen', 16]
      ];
      const picked = wordNums[Math.floor(Math.random() * wordNums.length)];
      const b = rand(3, 10);
      return {
        question: `What is ${picked[0]} plus ${b}?`,
        answer: String(picked[1] + b)
      };
    }
    default:
      return { question: 'What is 2 + 2?', answer: '4' };
  }
}

function rand(min, max) {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function generatePuzzles() {
  puzzles = [generateMathPuzzle(), generateMathPuzzle(), generateMathPuzzle()];
}

// ---- Confirmation Questions ----

const confirmationQuestions = [
  "You're about to access content that may not be good for you. Do you really want to continue?",
  "Think about how you'll feel after. Is this really worth your time and energy?",
  "Someone who cares about you wouldn't want you to see this. Do you still want to proceed?",
  "This content can affect your mental health and relationships. Are you sure?",
  "Would you be comfortable if your family knew you were accessing this? Continue anyway?",
  "Your future self is watching. Will they be proud of this choice? Still continue?",
  "There are so many better things you could do right now. Do you really want to do this?",
  "Every click shapes who you become. Is this the direction you want to go?"
];

function getRandomQuestions(count) {
  const shuffled = [...confirmationQuestions].sort(() => Math.random() - 0.5);
  return shuffled.slice(0, count);
}

let selectedConfirmQuestions = [];

// ---- UI Updates ----

function updateSteps() {
  const totalStep = currentPuzzle < 3 ? currentPuzzle : 3 + currentConfirm;
  document.querySelectorAll('.step').forEach((el, i) => {
    el.classList.remove('active', 'completed');
    if (i < totalStep) el.classList.add('completed');
    if (i === totalStep) el.classList.add('active');
  });
}

function showPuzzle() {
  if (currentPuzzle >= 3) {
    showConfirmPhase();
    return;
  }

  document.getElementById('puzzleCounter').textContent =
    `Puzzle ${currentPuzzle + 1} of 3 - Solve all to continue`;
  document.getElementById('puzzleQuestion').textContent = puzzles[currentPuzzle].question;
  document.getElementById('puzzleAnswer').value = '';
  document.getElementById('puzzleAnswer').focus();
  document.getElementById('puzzleStatus').className = 'status-msg';
  document.getElementById('puzzleStatus').textContent = '';
  updateSteps();
}

function showConfirmPhase() {
  document.getElementById('puzzlePhase').style.display = 'none';
  document.getElementById('confirmPhase').style.display = 'block';
  selectedConfirmQuestions = getRandomQuestions(3);
  showConfirmQuestion();
}

function showConfirmQuestion() {
  if (currentConfirm >= 3) {
    grantAccess();
    return;
  }

  document.getElementById('confirmCounter').textContent =
    `Question ${currentConfirm + 1} of 3`;
  document.getElementById('confirmQuestion').textContent =
    selectedConfirmQuestions[currentConfirm];
  updateSteps();
}

// ---- Event Handlers ----

document.getElementById('submitPuzzle').addEventListener('click', () => {
  const userAnswer = document.getElementById('puzzleAnswer').value.trim();
  const correct = puzzles[currentPuzzle].answer;

  if (userAnswer === correct) {
    currentPuzzle++;
    if (currentPuzzle >= 3) {
      showConfirmPhase();
    } else {
      showPuzzle();
    }
  } else {
    failedPuzzleAttempts++;
    const status = document.getElementById('puzzleStatus');

    if (failedPuzzleAttempts >= MAX_PUZZLE_FAILURES) {
      triggerLockout();
      return;
    }

    status.className = 'status-msg error';
    status.textContent = `Wrong answer! ${MAX_PUZZLE_FAILURES - failedPuzzleAttempts} attempts remaining.`;
    document.getElementById('puzzleAnswer').classList.add('shake');
    setTimeout(() => {
      document.getElementById('puzzleAnswer').classList.remove('shake');
    }, 500);
  }
});

document.getElementById('puzzleAnswer').addEventListener('keydown', (e) => {
  if (e.key === 'Enter') {
    document.getElementById('submitPuzzle').click();
  }
});

document.getElementById('confirmYes').addEventListener('click', () => {
  currentConfirm++;
  showConfirmQuestion();
});

document.getElementById('confirmNo').addEventListener('click', () => {
  showTurnedBack();
});

document.getElementById('proceedBtn').addEventListener('click', async () => {
  const response = await sendRuntimeMessage({
    type: 'CHALLENGE_PASSED',
    domain: targetDomain,
    targetUrl: targetUrl
  });

  if (response.success) {
    if (targetUrl === 'incognito') {
      window.location.href = 'https://www.google.com';
    } else {
      window.location.href = targetUrl || 'https://www.google.com';
    }
  }
});

document.getElementById('goHomeBtn').addEventListener('click', () => {
  window.location.href = 'https://www.google.com';
});

// ---- Lockout & Access ----

async function triggerLockout() {
  await sendRuntimeMessage({ type: 'CHALLENGE_FAILED' });
  window.location.href = getExtensionUrl('lockout/lockout.html');
}

function grantAccess() {
  document.getElementById('confirmPhase').style.display = 'none';
  document.getElementById('successPhase').style.display = 'block';
  updateSteps();
}

function showTurnedBack() {
  document.getElementById('confirmPhase').style.display = 'none';
  document.getElementById('turnedBackPhase').style.display = 'block';
}

// ---- Check lockout on load ----

async function init() {
  const response = await sendRuntimeMessage({ type: 'CHECK_LOCKOUT' });
  if (response.isLockedOut) {
    window.location.href = getExtensionUrl('lockout/lockout.html');
    return;
  }

  generatePuzzles();
  showPuzzle();
}

function sendRuntimeMessage(message) {
  if (typeof chrome === 'undefined' || !chrome.runtime?.sendMessage) {
    return Promise.resolve({ success: true, isLockedOut: false });
  }

  return chrome.runtime.sendMessage(message);
}

function getExtensionUrl(path) {
  if (typeof chrome === 'undefined' || !chrome.runtime?.getURL) {
    return `../${path}`;
  }

  return chrome.runtime.getURL(path);
}

init();
