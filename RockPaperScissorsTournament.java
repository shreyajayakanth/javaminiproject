
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class RockPaperScissorsTournament {

    private static final int PORT = 8080;

    private static final String HTML = """
    <!DOCTYPE html>
    <html lang="en">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Championship Arena | Rock Paper Scissors</title>

        <style>
            * {
                margin: 0;
                padding: 0;
                box-sizing: border-box;
            }

            :root {
                --bg: #0b1020;
                --panel: #151d35;
                --panel-light: #202b49;
                --cyan: #55e6d0;
                --purple: #a78bfa;
                --white: #f5f7ff;
                --muted: #a5b0ca;
                --border: rgba(255,255,255,0.10);
            }

            body {
                font-family: 'Segoe UI', Arial, sans-serif;
                min-height: 100vh;
                color: var(--white);
                background:
                    radial-gradient(circle at 10% 5%, #27345b 0, transparent 35%),
                    radial-gradient(circle at 90% 90%, #33245b 0, transparent 35%),
                    var(--bg);
                padding: 25px 16px 40px;
            }

            button, input, select {
                font: inherit;
            }

            button {
                cursor: pointer;
            }

            .container {
                max-width: 1050px;
                margin: auto;
            }

            .navbar {
                display: flex;
                align-items: center;
                justify-content: space-between;
                margin-bottom: 45px;
                gap: 15px;
            }

            .brand {
                font-weight: 800;
                letter-spacing: 1px;
                font-size: 18px;
            }

            .brand span {
                color: var(--cyan);
            }

            .nav-tag {
                color: var(--cyan);
                background: rgba(85,230,208,.10);
                border: 1px solid rgba(85,230,208,.25);
                padding: 8px 14px;
                border-radius: 30px;
                font-size: 12px;
                letter-spacing: 1px;
            }

            .hero {
                text-align: center;
                margin-bottom: 35px;
            }

            .eyebrow {
                color: var(--cyan);
                letter-spacing: 4px;
                font-size: 11px;
                font-weight: bold;
                margin-bottom: 15px;
            }

            .hero h1 {
                font-size: clamp(32px, 6vw, 55px);
                line-height: 1.15;
                margin-bottom: 14px;
                letter-spacing: -1.5px;
            }

            .hero h1 span {
                color: var(--cyan);
            }

            .hero p {
                color: var(--muted);
                line-height: 1.7;
                max-width: 570px;
                margin: auto;
            }

            .card {
                background: linear-gradient(
                    145deg,
                    rgba(32,43,73,.95),
                    rgba(19,27,49,.95)
                );
                border: 1px solid var(--border);
                border-radius: 22px;
                padding: 28px;
                box-shadow: 0 18px 50px rgba(0,0,0,.18);
            }

            .setup-card {
                max-width: 720px;
                margin: auto;
            }

            .section-heading {
                font-size: 21px;
                margin-bottom: 7px;
            }

            .section-description {
                color: var(--muted);
                font-size: 13px;
                margin-bottom: 25px;
                line-height: 1.6;
            }

            .form-group {
                margin-bottom: 21px;
            }

            .form-group label {
                display: block;
                font-size: 13px;
                font-weight: 600;
                margin-bottom: 9px;
                color: #e3e9fa;
            }

            input, select {
                width: 100%;
                padding: 14px 15px;
                background: #10182e;
                border: 1px solid #354362;
                border-radius: 11px;
                outline: none;
                color: white;
                transition: .2s;
            }

            input:focus, select:focus {
                border-color: var(--cyan);
                box-shadow: 0 0 0 3px rgba(85,230,208,.10);
            }

            input::placeholder {
                color: #71809f;
            }

            .mode-grid {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 14px;
            }

            .mode-option {
                background: #10182e;
                border: 1px solid #354362;
                padding: 19px;
                border-radius: 14px;
                cursor: pointer;
                transition: .2s;
                text-align: left;
            }

            .mode-option:hover {
                border-color: var(--cyan);
            }

            .mode-option.active {
                border-color: var(--cyan);
                background: rgba(85,230,208,.09);
                box-shadow: 0 0 0 1px var(--cyan);
            }

            .mode-icon {
                font-size: 28px;
                margin-bottom: 10px;
            }

            .mode-option h3 {
                font-size: 14px;
                margin-bottom: 5px;
            }

            .mode-option p {
                color: var(--muted);
                font-size: 11px;
                line-height: 1.5;
            }

            .round-grid {
                display: grid;
                grid-template-columns: repeat(5, 1fr);
                gap: 9px;
            }

            .round-option {
                padding: 13px 5px;
                border-radius: 10px;
                border: 1px solid #354362;
                background: #10182e;
                color: white;
                font-weight: bold;
                transition: .2s;
            }

            .round-option.active {
                background: var(--cyan);
                color: #091725;
                border-color: var(--cyan);
            }

            .hint {
                color: var(--muted);
                font-size: 11px;
                margin-top: 9px;
            }

            .primary-btn {
                width: 100%;
                padding: 16px;
                border: none;
                border-radius: 12px;
                color: #081725;
                font-weight: 800;
                font-size: 15px;
                background: linear-gradient(100deg, #55e6d0, #8ee9cb);
                transition: .2s;
                margin-top: 10px;
            }

            .primary-btn:hover {
                transform: translateY(-2px);
                box-shadow: 0 10px 25px rgba(85,230,208,.18);
            }

            .error {
                color: #ff9090;
                font-size: 13px;
                text-align: center;
                margin-top: 12px;
                min-height: 18px;
            }

            .game-screen {
                display: none;
            }

            .game-top {
                display: flex;
                justify-content: space-between;
                align-items: center;
                flex-wrap: wrap;
                gap: 12px;
                margin-bottom: 20px;
            }

            .game-top h2 {
                font-size: 23px;
            }

            .game-top p {
                color: var(--muted);
                font-size: 12px;
                margin-top: 5px;
            }

            .outline-btn {
                background: transparent;
                border: 1px solid #566484;
                color: white;
                padding: 10px 15px;
                border-radius: 9px;
                font-size: 12px;
            }

            .outline-btn:hover {
                border-color: var(--cyan);
                color: var(--cyan);
            }

            .progress-card {
                margin-bottom: 17px;
            }

            .progress-top {
                display: flex;
                justify-content: space-between;
                gap: 10px;
                margin-bottom: 12px;
                font-size: 13px;
            }

            .progress-top span:last-child {
                color: var(--cyan);
                font-weight: bold;
            }

            .progress-track {
                height: 8px;
                background: #0d152a;
                border-radius: 20px;
                overflow: hidden;
            }

            .progress-fill {
                width: 0%;
                height: 100%;
                background: linear-gradient(90deg, var(--cyan), var(--purple));
                transition: width .3s;
            }

            .scoreboard {
                display: grid;
                grid-template-columns: 1fr auto 1fr;
                gap: 13px;
                align-items: center;
                margin-bottom: 18px;
            }

            .player-card {
                text-align: center;
                background: #10182e;
                padding: 23px 10px;
                border: 1px solid var(--border);
                border-radius: 17px;
            }

            .player-avatar {
                font-size: 30px;
                margin-bottom: 10px;
            }

            .player-name {
                font-size: 13px;
                font-weight: bold;
                overflow-wrap: anywhere;
            }

            .player-score {
                font-size: 42px;
                color: var(--cyan);
                font-weight: 800;
                margin-top: 8px;
            }

            .vs {
                color: var(--purple);
                font-size: 13px;
                font-weight: 900;
            }

            .draw-count {
                text-align: center;
                color: var(--muted);
                font-size: 12px;
                margin-bottom: 20px;
            }

            .draw-count strong {
                color: white;
            }

            .play-card {
                text-align: center;
            }

            .play-card h2 {
                font-size: 20px;
                margin-bottom: 8px;
            }

            .play-card > p {
                color: var(--muted);
                font-size: 13px;
            }

            .choices {
                display: grid;
                grid-template-columns: repeat(3, 1fr);
                gap: 14px;
                margin: 25px 0;
            }

            .choice {
                background: #10182e;
                border: 1px solid #3b496b;
                color: white;
                border-radius: 16px;
                padding: 21px 8px;
                transition: .2s;
            }

            .choice:hover:not(:disabled) {
                border-color: var(--cyan);
                background: #1d3150;
                transform: translateY(-5px);
            }

            .choice:disabled {
                opacity: .4;
                cursor: not-allowed;
            }

            .choice .emoji {
                font-size: 40px;
                display: block;
                margin-bottom: 12px;
            }

            .choice span:last-child {
                font-size: 13px;
                font-weight: bold;
            }

            .result-box {
                background: rgba(85,230,208,.07);
                border: 1px solid rgba(85,230,208,.20);
                border-radius: 13px;
                padding: 18px;
                margin-top: 12px;
                min-height: 82px;
            }

            .result-box h3 {
                color: var(--cyan);
                font-size: 17px;
                margin-bottom: 8px;
            }

            .result-box p {
                color: var(--muted);
                font-size: 12px;
                line-height: 1.6;
            }

            .history-card {
                margin-top: 18px;
            }

            .history-card h2 {
                font-size: 18px;
                margin-bottom: 18px;
            }

            .history-list {
                list-style: none;
            }

            .history-list li {
                display: flex;
                justify-content: space-between;
                align-items: center;
                gap: 10px;
                padding: 13px 0;
                border-bottom: 1px solid var(--border);
                font-size: 12px;
                color: #dce4f8;
            }

            .history-list li:last-child {
                border-bottom: none;
            }

            .history-result {
                color: var(--cyan);
                font-weight: bold;
                white-space: nowrap;
            }

            .champion {
                display: none;
                text-align: center;
                margin-top: 18px;
                background: linear-gradient(135deg, #31265b, #173b52);
                border: 1px solid rgba(167,139,250,.4);
                padding: 30px 20px;
                border-radius: 18px;
            }

            .champion .trophy {
                font-size: 55px;
            }

            .champion h2 {
                font-size: 26px;
                color: #d6c5ff;
                margin: 12px 0;
            }

            .champion p {
                color: var(--muted);
                font-size: 13px;
                line-height: 1.6;
            }

            .champion-buttons {
                display: flex;
                justify-content: center;
                gap: 10px;
                flex-wrap: wrap;
                margin-top: 20px;
            }

            .champion-buttons button {
                width: auto;
                min-width: 145px;
                padding: 13px 18px;
            }

            .hidden {
                display: none !important;
            }

            footer {
                text-align: center;
                color: #71809f;
                font-size: 11px;
                margin-top: 35px;
                line-height: 1.8;
            }

            @media(max-width: 600px) {
                .card {
                    padding: 20px 15px;
                }

                .mode-grid {
                    grid-template-columns: 1fr;
                }

                .round-grid {
                    gap: 5px;
                }

                .round-option {
                    font-size: 12px;
                }

                .scoreboard {
                    gap: 6px;
                }

                .player-score {
                    font-size: 32px;
                }

                .player-name {
                    font-size: 11px;
                }

                .choice {
                    padding: 16px 4px;
                }

                .choice .emoji {
                    font-size: 32px;
                }

                .history-list li {
                    align-items: flex-start;
                }
            }
        </style>
    </head>

    <body>
    <div class="container">

        <nav class="navbar">
            <div class="brand">ARENA<span>.</span></div>
            <div class="nav-tag">● TOURNAMENT MODE</div>
        </nav>

        <header class="hero">
            <div class="eyebrow">THE ULTIMATE CLASSIC GAME</div>
            <h1>ROCK PAPER <span>SCISSORS</span></h1>
            <p>
                Every move counts. Every round matters.
                Challenge the computer or compete with a friend
                and claim your championship title.
            </p>
        </header>

        <!-- SETUP SCREEN -->
        <section id="setupScreen" class="card setup-card">

            <h2 class="section-heading">Create Your Tournament</h2>
            <p class="section-description">
                Personalize your match before entering the arena.
            </p>

            <div class="form-group">
                <label>01 / Select Game Mode</label>

                <div class="mode-grid">
                    <div class="mode-option active"
                         id="computerMode"
                         onclick="selectMode('computer')">

                        <div class="mode-icon">🤖</div>
                        <h3>Player vs Computer</h3>
                        <p>Challenge the computer and test your strategy.</p>
                    </div>

                    <div class="mode-option"
                         id="twoMode"
                         onclick="selectMode('two')">

                        <div class="mode-icon">👥</div>
                        <h3>Two Players</h3>
                        <p>Invite a friend and compete together.</p>
                    </div>
                </div>
            </div>

            <div class="form-group">
                <label for="player1Name">02 / Your Name</label>
                <input id="player1Name"
                       maxlength="20"
                       placeholder="Enter your name">
            </div>

            <div class="form-group hidden" id="opponentGroup">
                <label for="player2Name">03 / Opponent Name</label>
                <input id="player2Name"
                       maxlength="20"
                       placeholder="Enter opponent's name">
            </div>

            <div class="form-group">
                <label>03 / Number of Rounds</label>

                <div class="round-grid">
                    <button class="round-option"
                            onclick="selectRounds(3)">3</button>
                    <button class="round-option active"
                            onclick="selectRounds(5)">5</button>
                    <button class="round-option"
                            onclick="selectRounds(7)">7</button>
                    <button class="round-option"
                            onclick="selectRounds(9)">9</button>
                    <button class="round-option"
                            onclick="selectRounds(11)">11</button>
                </div>

                <p class="hint">
                    Choose how many rounds your tournament will contain.
                    The player with the most wins becomes champion.
                </p>
            </div>

            <button class="primary-btn" onclick="startTournament()">
                ENTER THE ARENA &nbsp; →
            </button>

            <div class="error" id="setupError"></div>
        </section>

        <!-- GAME SCREEN -->
        <section id="gameScreen" class="game-screen">

            <div class="game-top">
                <div>
                    <h2>Championship Arena</h2>
                    <p id="matchDescription">Your tournament is underway.</p>
                </div>

                <button class="outline-btn" onclick="newTournament()">
                    ← New Tournament
                </button>
            </div>

            <div class="card progress-card">
                <div class="progress-top">
                    <span>TOURNAMENT PROGRESS</span>
                    <span id="progressText">0 / 5 ROUNDS</span>
                </div>

                <div class="progress-track">
                    <div class="progress-fill" id="progressFill"></div>
                </div>
            </div>

            <div class="card">
                <div class="progress-top">
                    <span>LIVE SCOREBOARD</span>
                    <span id="roundLabel">ROUND 1</span>
                </div>

                <div class="scoreboard">
                    <div class="player-card">
                        <div class="player-avatar">👤</div>
                        <div class="player-name" id="gameP1Name">Player 1</div>
                        <div class="player-score" id="p1Score">0</div>
                    </div>

                    <div class="vs">VS</div>

                    <div class="player-card">
                        <div class="player-avatar" id="p2Avatar">🤖</div>
                        <div class="player-name" id="gameP2Name">Computer</div>
                        <div class="player-score" id="p2Score">0</div>
                    </div>
                </div>

                <div class="draw-count">
                    DRAW ROUNDS: <strong id="drawScore">0</strong>
                </div>
            </div>

            <div class="card play-card">
                <h2 id="instruction">Choose Your Move</h2>
                <p id="playDescription">
                    Select one of the three choices below.
                </p>

                <div class="choices" id="p1Choices">
                    <button class="choice" onclick="choose('rock')">
                        <span class="emoji">✊</span>
                        <span>ROCK</span>
                    </button>

                    <button class="choice" onclick="choose('paper')">
                        <span class="emoji">✋</span>
                        <span>PAPER</span>
                    </button>

                    <button class="choice" onclick="choose('scissors')">
                        <span class="emoji">✌️</span>
                        <span>SCISSORS</span>
                    </button>
                </div>

                <div id="p2Area" class="hidden">
                    <p style="color:var(--purple);margin-bottom:10px">
                        Player 1 has selected. Pass the device to Player 2.
                    </p>

                    <div class="choices">
                        <button class="choice" onclick="choosePlayer2('rock')">
                            <span class="emoji">✊</span>
                            <span>ROCK</span>
                        </button>

                        <button class="choice" onclick="choosePlayer2('paper')">
                            <span class="emoji">✋</span>
                            <span>PAPER</span>
                        </button>

                        <button class="choice" onclick="choosePlayer2('scissors')">
                            <span class="emoji">✌️</span>
                            <span>SCISSORS</span>
                        </button>
                    </div>
                </div>

                <div class="result-box">
                    <h3 id="resultTitle">Ready for the challenge?</h3>
                    <p id="resultDetail">
                        Your round results will appear here.
                    </p>
                </div>
            </div>

            <div class="champion" id="championBox">
                <div class="trophy">🏆</div>
                <h2 id="championName">Champion!</h2>
                <p id="championMessage">
                    Congratulations on winning the tournament.
                </p>

                <div class="champion-buttons">
                    <button class="primary-btn" onclick="playAgain()">
                        Play Again
                    </button>

                    <button class="outline-btn" onclick="newTournament()">
                        New Tournament
                    </button>
                </div>
            </div>

            <div class="card history-card">
                <h2>📜 &nbsp; Match History</h2>

                <ol class="history-list" id="history">
                    <li>No rounds played yet.</li>
                </ol>
            </div>

        </section>

        <footer>
            ROCK PAPER SCISSORS CHAMPIONSHIP ARENA
            <br>
            Designed with HTML, CSS, JavaScript and Core Java
        </footer>

    </div>

    <script>
        let mode = "computer";
        let totalRounds = 5;
        let firstMove = "";
        let tournamentFinished = false;

        function selectMode(selected) {
            mode = selected;

            document.getElementById("computerMode")
                .classList.toggle("active", selected === "computer");

            document.getElementById("twoMode")
                .classList.toggle("active", selected === "two");

            document.getElementById("opponentGroup")
                .classList.toggle("hidden", selected !== "two");
        }

        function selectRounds(number) {
            totalRounds = number;

            document.querySelectorAll(".round-option")
                .forEach(button => {
                    button.classList.toggle(
                        "active",
                        Number(button.textContent) === number
                    );
                });
        }

        async function startTournament() {
            const name1 = document.getElementById("player1Name")
                .value.trim();

            const name2 = document.getElementById("player2Name")
                .value.trim();

            const error = document.getElementById("setupError");
            error.textContent = "";

            if (!name1) {
                error.textContent = "Please enter your name.";
                return;
            }

            if (mode === "two" && !name2) {
                error.textContent = "Please enter your opponent's name.";
                return;
            }

            if (mode === "two" &&
                name1.toLowerCase() === name2.toLowerCase()) {
                error.textContent = "Please enter two different names.";
                return;
            }

            try {
                const body = new URLSearchParams({
                    mode: mode,
                    player1Name: name1,
                    player2Name: name2,
                    totalRounds: totalRounds
                });

                const response = await fetch("/api/start", {
                    method: "POST",
                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },
                    body: body
                });

                const data = await response.json();

                if (!response.ok) {
                    error.textContent = data.error;
                    return;
                }

                firstMove = "";
                tournamentFinished = false;

                document.getElementById("setupScreen").style.display =
                    "none";

                document.getElementById("gameScreen").style.display =
                    "block";

                document.getElementById("matchDescription").textContent =
                    name1 + " vs " +
                    (mode === "computer" ? "Computer" : name2);

                display(data);

                window.scrollTo({ top: 0, behavior: "smooth" });

            } catch (error) {
                error.textContent = "Could not connect to the game server.";
            }
        }

        async function choose(move) {
            if (tournamentFinished) return;

            if (mode === "two") {
                firstMove = move;

                document.getElementById("p1Choices")
                    .classList.add("hidden");

                document.getElementById("p2Area")
                    .classList.remove("hidden");

                document.getElementById("instruction").textContent =
                    "Player 2, make your move";

                document.getElementById("playDescription").textContent =
                    "Choose your move without seeing Player 1's choice.";

                document.getElementById("resultTitle").textContent =
                    "Waiting for Player 2...";

                document.getElementById("resultDetail").textContent =
                    "The round result will be revealed after Player 2 chooses.";

                return;
            }

            await playRound(move, "");
        }

        async function choosePlayer2(move) {
            if (!firstMove) return;

            const savedMove = firstMove;
            firstMove = "";

            document.getElementById("p2Area")
                .classList.add("hidden");

            document.getElementById("p1Choices")
                .classList.remove("hidden");

            await playRound(savedMove, move);
        }

        async function playRound(move1, move2) {
            try {
                const body = new URLSearchParams({
                    player1: move1,
                    player2: move2
                });

                const response = await fetch("/api/play", {
                    method: "POST",
                    headers: {
                        "Content-Type":
                            "application/x-www-form-urlencoded"
                    },
                    body: body
                });

                const data = await response.json();

                if (!response.ok) {
                    document.getElementById("resultTitle").textContent =
                        data.error;
                    return;
                }

                display(data);

            } catch (error) {
                document.getElementById("resultTitle").textContent =
                    "Connection error. Please try again.";
            }
        }

        function display(data) {
            document.getElementById("gameP1Name").textContent =
                data.player1Name;

            document.getElementById("gameP2Name").textContent =
                data.player2Name;

            document.getElementById("p2Avatar").textContent =
                data.mode === "computer" ? "🤖" : "👤";

            document.getElementById("p1Score").textContent =
                data.player1Score;

            document.getElementById("p2Score").textContent =
                data.player2Score;

            document.getElementById("drawScore").textContent =
                data.draws;

            document.getElementById("roundLabel").textContent =
                data.tournamentFinished
                    ? "COMPLETED"
                    : "ROUND " + (data.roundNumber + 1);

            document.getElementById("progressText").textContent =
                data.roundNumber + " / " + data.totalRounds + " ROUNDS";

            const percentage =
                (data.roundNumber / data.totalRounds) * 100;

            document.getElementById("progressFill").style.width =
                percentage + "%";

            document.getElementById("resultTitle").textContent =
                data.message;

            document.getElementById("resultDetail").textContent =
                data.detail || "Choose your move to begin.";

            const history = document.getElementById("history");
            history.innerHTML = "";

            if (data.history.length === 0) {
                history.innerHTML = "<li>No rounds played yet.</li>";
            } else {
                data.history.forEach(item => {
                    const li = document.createElement("li");
                    const text = document.createElement("span");
                    const result = document.createElement("span");

                    text.textContent = item.detail;
                    result.textContent = item.result;
                    result.className = "history-result";

                    li.appendChild(text);
                    li.appendChild(result);
                    history.appendChild(li);
                });
            }

            tournamentFinished = data.tournamentFinished;

            if (tournamentFinished) {
                document.getElementById("p1Choices")
                    .classList.add("hidden");

                document.getElementById("p2Area")
                    .classList.add("hidden");

                document.getElementById("instruction").textContent =
                    "Tournament completed!";

                document.getElementById("championBox").style.display =
                    "block";

                document.getElementById("championName").textContent =
                    data.winner === "TIE"
                        ? "It's a Tie!"
                        : "🏆 " + data.winner + " Wins!";

                document.getElementById("championMessage").textContent =
                    data.winner === "TIE"
                        ? "Both players finished with the same number of wins."
                        : "Congratulations! You have conquered the arena.";

            } else {
                document.getElementById("championBox").style.display =
                    "none";

                document.getElementById("instruction").textContent =
                    "Choose Your Move";

                document.getElementById("playDescription").textContent =
                    "Select one of the three choices below.";

                document.getElementById("p1Choices")
                    .classList.remove("hidden");
            }
        }

        async function newTournament() {
            await fetch("/api/reset", { method: "POST" });

            firstMove = "";
            tournamentFinished = false;

            document.getElementById("gameScreen").style.display =
                "none";

            document.getElementById("setupScreen").style.display =
                "block";

            document.getElementById("championBox").style.display =
                "none";

            document.getElementById("setupError").textContent = "";

            window.scrollTo({ top: 0, behavior: "smooth" });
        }

        async function playAgain() {
            await newTournament();
        }
    </script>

    </body>
    </html>
    """;

    public static void main(String[] args) throws IOException {

        Tournament tournament = new Tournament();
        GameEngine engine = new GameEngine(tournament);

        HttpServer server = HttpServer.create(
            new InetSocketAddress(PORT), 0
        );

        server.createContext("/", exchange -> {
            if (!exchange.getRequestMethod().equals("GET")) {
                sendJson(exchange, 405, errorJson("GET required."));
                return;
            }

            send(exchange, 200, HTML, "text/html; charset=UTF-8");
        });

        server.createContext("/api/start", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                sendJson(exchange, 405, errorJson("POST required."));
                return;
            }

            Map<String, String> form = readForm(exchange);

            String mode = form.getOrDefault("mode", "");
            String name1 = form.getOrDefault("player1Name", "");
            String name2 = form.getOrDefault("player2Name", "");

            int rounds;

            try {
                rounds = Integer.parseInt(
                    form.getOrDefault("totalRounds", "5")
                );
            } catch (NumberFormatException e) {
                sendJson(exchange, 400,
                    errorJson("Invalid number of rounds."));
                return;
            }

            String error = engine.start(mode, name1, name2, rounds);

            if (error != null) {
                sendJson(exchange, 400, errorJson(error));
            } else {
                sendJson(exchange, 200, engine.getState(
                    "Tournament started! Good luck!", ""
                ));
            }
        });

        server.createContext("/api/play", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                sendJson(exchange, 405, errorJson("POST required."));
                return;
            }

            Map<String, String> form = readForm(exchange);

            String move1 = form.getOrDefault("player1", "");
            String move2 = form.getOrDefault("player2", "");

            String result = engine.play(move1, move2);

            if (result.startsWith("ERROR:")) {
                sendJson(exchange, 400,
                    errorJson(result.substring(6)));
            } else {
                sendJson(exchange, 200, result);
            }
        });

        server.createContext("/api/state", exchange -> {
            sendJson(exchange, 200, engine.getState(
                "Welcome to the Championship Arena!", ""
            ));
        });

        server.createContext("/api/reset", exchange -> {

            if (!exchange.getRequestMethod().equals("POST")) {
                sendJson(exchange, 405, errorJson("POST required."));
                return;
            }

            engine.reset();
            sendJson(exchange, 200, engine.getState(
                "Tournament reset.", ""
            ));
        });

        server.start();

        System.out.println("========================================");
        System.out.println("   CHAMPIONSHIP ARENA STARTED");
        System.out.println("========================================");
        System.out.println("Open: http://localhost:" + PORT);
        System.out.println("Keep this terminal running.");
        System.out.println("Press Ctrl+C to stop.");
        System.out.println("========================================");
    }

    // FORM DATA READER

    private static Map<String, String> readForm(
            HttpExchange exchange) throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8
            );

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            data.put(key, value);
        }

        return data;
    }

    // HTTP RESPONSE HANDLER

    private static void send(
            HttpExchange exchange,
            int status,
            String content,
            String contentType) throws IOException {

        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        send(exchange, status, json,
            "application/json; charset=UTF-8");
    }

    private static String errorJson(String message) {
        return "{\"error\":\"" + escape(message) + "\"}";
    }

    private static String escape(String value) {
        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }

    // CLASS 2: TOURNAMENT

    static class Tournament {

        private String player1Name;
        private String player2Name;
        private String mode;

        private int totalRounds;
        private int roundNumber;

        private int player1Score;
        private int player2Score;
        private int draws;

        private boolean finished;
        private String winner = "";

        private final List<RoundResult> history =
            new ArrayList<>();

        public synchronized void setup(
                String mode,
                String name1,
                String name2,
                int rounds) {

            reset();

            this.mode = mode;
            this.player1Name = name1;
            this.player2Name = name2;
            this.totalRounds = rounds;
        }

        public synchronized void addResult(
                RoundResult result) {

            history.add(result);
            roundNumber++;

            if (result.winner.equals(player1Name)) {
                player1Score++;
            } else if (result.winner.equals(player2Name)) {
                player2Score++;
            } else {
                draws++;
            }

            if (roundNumber >= totalRounds) {
                finished = true;

                if (player1Score > player2Score) {
                    winner = player1Name;
                } else if (player2Score > player1Score) {
                    winner = player2Name;
                } else {
                    winner = "TIE";
                }
            }
        }

        public synchronized String getState(
                String message, String detail) {

            StringBuilder json = new StringBuilder("[");

            for (int i = 0; i < history.size(); i++) {
                if (i > 0) json.append(",");

                RoundResult r = history.get(i);

                json.append("{")
                    .append("\"detail\":\"")
                    .append(escape(r.detail))
                    .append("\",")
                    .append("\"result\":\"")
                    .append(escape(r.result))
                    .append("\"}");
            }

            json.append("]");

            return "{"
                + "\"player1Name\":\"" + escape(player1Name) + "\","
                + "\"player2Name\":\"" + escape(player2Name) + "\","
                + "\"mode\":\"" + mode + "\","
                + "\"totalRounds\":" + totalRounds + ","
                + "\"roundNumber\":" + roundNumber + ","
                + "\"player1Score\":" + player1Score + ","
                + "\"player2Score\":" + player2Score + ","
                + "\"draws\":" + draws + ","
                + "\"tournamentFinished\":" + finished + ","
                + "\"winner\":\"" + escape(winner) + "\","
                + "\"message\":\"" + escape(message) + "\","
                + "\"detail\":\"" + escape(detail) + "\","
                + "\"history\":" + json
                + "}";
        }

        public synchronized void reset() {
            player1Name = "";
            player2Name = "";
            mode = "";
            totalRounds = 5;
            roundNumber = 0;
            player1Score = 0;
            player2Score = 0;
            draws = 0;
            finished = false;
            winner = "";
            history.clear();
        }

        public synchronized String getPlayer1Name() {
            return player1Name;
        }

        public synchronized String getPlayer2Name() {
            return player2Name;
        }

        public synchronized String getMode() {
            return mode;
        }

        public synchronized int getTotalRounds() {
            return totalRounds;
        }

        public synchronized int getRoundNumber() {
            return roundNumber;
        }

        public synchronized boolean isFinished() {
            return finished;
        }
    }

    // CLASS 3: ROUND RESULT

    static class RoundResult {

        String detail;
        String result;
        String winner;

        public RoundResult(
                String detail,
                String result,
                String winner) {

            this.detail = detail;
            this.result = result;
            this.winner = winner;
        }
    }

    // CLASS 4: GAME ENGINE

    static class GameEngine {

        private final Tournament tournament;
        private final Random random = new Random();

        private final String[] choices = {
            "rock", "paper", "scissors"
        };

        public GameEngine(Tournament tournament) {
            this.tournament = tournament;
        }

        public synchronized String start(
                String mode,
                String name1,
                String name2,
                int rounds) {

            name1 = name1.trim();
            name2 = name2.trim();

            if (!mode.equals("computer") && !mode.equals("two")) {
                return "Please select a valid game mode.";
            }

            if (name1.isEmpty() || name1.length() > 20) {
                return "Player 1 name must contain 1 to 20 characters.";
            }

            if (mode.equals("two")) {
                if (name2.isEmpty() || name2.length() > 20) {
                    return "Player 2 name must contain 1 to 20 characters.";
                }

                if (name1.equalsIgnoreCase(name2)) {
                    return "Please enter two different player names.";
                }
            } else {
                name2 = "Computer";
            }

            if (rounds != 3 && rounds != 5 &&
                rounds != 7 && rounds != 9 &&
                rounds != 11) {

                return "Choose 3, 5, 7, 9 or 11 rounds.";
            }

            tournament.setup(mode, name1, name2, rounds);

            return null;
        }

        private boolean isValidChoice(String choice) {
            return choice.equals("rock")
                || choice.equals("paper")
                || choice.equals("scissors");
        }

        private boolean beats(String first, String second) {
            return (first.equals("rock")
                    && second.equals("scissors"))
                || (first.equals("paper")
                    && second.equals("rock"))
                || (first.equals("scissors")
                    && second.equals("paper"));
        }

        public synchronized String play(
                String move1,
                String move2) {

            if (tournament.getPlayer1Name().isEmpty()) {
                return "ERROR:Start a tournament first.";
            }

            if (tournament.isFinished()) {
                return "ERROR:The tournament has already finished.";
            }

            move1 = move1.toLowerCase().trim();
            move2 = move2.toLowerCase().trim();

            if (!isValidChoice(move1)) {
                return "ERROR:Invalid Player 1 move.";
            }

            String mode = tournament.getMode();

            if (mode.equals("computer")) {
                move2 = choices[random.nextInt(choices.length)];
            } else if (!isValidChoice(move2)) {
                return "ERROR:Invalid Player 2 move.";
            }

            String name1 = tournament.getPlayer1Name();
            String name2 = tournament.getPlayer2Name();

            String result;
            String roundWinner;

            if (move1.equals(move2)) {
                result = "DRAW";
                roundWinner = "";
            } else if (beats(move1, move2)) {
                result = name1 + " wins!";
                roundWinner = name1;
            } else {
                result = name2 + " wins!";
                roundWinner = name2;
            }

            String detail = name1 + ": " + move1
                + " | " + name2 + ": " + move2;

            RoundResult round = new RoundResult(
                detail, result, roundWinner
            );

            tournament.addResult(round);

            String message = "Round " +
                tournament.getRoundNumber() + ": " + result;

            if (tournament.isFinished()) {
                if (tournamentWinnerIsTie()) {
                    message = "Tournament finished! It's a tie!";
                } else {
                    message = "Tournament finished! "
                        + tournament.getState("", "").split(
                            "\"winner\":\"", 2
                        )[1].split("\"", 2)[0]
                        + " is the champion!";
                }
            }

            return tournament.getState(message, detail);
        }

        private boolean tournamentWinnerIsTie() {
            return tournament.getState("", "")
                .contains("\"winner\":\"TIE\"");
        }

        public synchronized String getState(
                String message, String detail) {

            return tournament.getState(message, detail);
        }

        public synchronized void reset() {
            tournament.reset();
        }
    }
}
