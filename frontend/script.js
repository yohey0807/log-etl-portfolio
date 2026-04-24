document.getElementById("loadButton").addEventListener("click", loadEvents);

async function loadEvents() {
  const message = document.getElementById("message");
  const table = document.getElementById("eventTable");

  try {
    message.textContent = "取得中...";
    table.innerHTML = "";

    const response = await fetch("http://localhost:8080/api/events");

    if (!response.ok) {
      throw new Error(`HTTPエラー: ${response.status}`);
    }

    const data = await response.json();
    console.log("レスポンス全体:", data);
    console.log("content:", data.content);

    if (!data.content || !Array.isArray(data.content)) {
      throw new Error("レスポンスの content が配列ではありません");
    }

    data.content.forEach(event => {
      const tr = document.createElement("tr");

      tr.innerHTML = `
        <td>${event.id}</td>
        <td>${event.eventTime}</td>
        <td>${event.level}</td>
        <td>${event.message}</td>
        <td>${event.source}</td>
      `;

      table.appendChild(tr);
    });

    message.textContent = `取得成功: ${data.content.length}件`;
  } catch (error) {
    console.error("取得エラー:", error);
    message.textContent = `取得エラー: ${error.message}`;
  }
}
