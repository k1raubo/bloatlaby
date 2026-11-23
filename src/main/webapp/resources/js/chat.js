/**
 * Receives chat messages through a web socket. The text is inserted with textContent, so HTML sent by a user is displayed
 * and not interpreted.
 */
(() => {
    const RECONNECT_DELAY = 3000;

    const log = document.getElementById("chat-log");

    function show(message) {
        const item = document.createElement("li");
        item.className = "chat-message";

        const meta = document.createElement("span");
        meta.className = "chat-meta";
        if (message.recipient) {
            item.classList.add("chat-message-private");
            meta.textContent = `${message.time} · ${message.sender} ${log.dataset.to} ${message.recipient}`;
        } else {
            meta.textContent = `${message.time} · ${message.sender} ${log.dataset.everyone}`;
        }

        const text = document.createElement("span");
        text.textContent = message.text;

        item.append(meta, text);
        log.append(item);
        log.scrollTop = log.scrollHeight;
    }

    function connect() {
        const protocol = location.protocol === "https:" ? "wss" : "ws";
        const socket = new WebSocket(`${protocol}://${location.host}${log.dataset.socket}`);
        socket.onmessage = event => show(JSON.parse(event.data));
        socket.onclose = event => {
            // 1008: the user logged out, there is nothing to reconnect to.
            if (event.code !== 1008) {
                setTimeout(connect, RECONNECT_DELAY);
            }
        };
    }

    connect();
})();
