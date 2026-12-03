document.addEventListener("DOMContentLoaded", () => {
    document.getElementById("randomDataBtn").addEventListener("click", () => {
        const arr = Array.from({ length: 10 }, () => Math.floor(Math.random() * 900) + 50);
        document.getElementById("sortInput").value = arr.join(", ");
    });

    document.getElementById("runSortBtn").addEventListener("click", async () => {
        const res = await apiPostForm("/api/sort", {
            algorithm: document.getElementById("sortAlgo").value,
            order: document.getElementById("sortOrder").value,
            data: document.getElementById("sortInput").value
        });
        document.getElementById("sortOutput").textContent = JSON.stringify(res, null, 2);
    });

    document.getElementById("loadTreesBtn").addEventListener("click", async () => {
        const res = await apiGet("/api/dsa/tree");
        document.getElementById("treeOutput").textContent = JSON.stringify(res, null, 2);
    });

    document.getElementById("loadHashBtn").addEventListener("click", async () => {
        const res = await apiGet("/api/dsa/hashtable");
        document.getElementById("hashOutput").textContent = JSON.stringify(res, null, 2);
    });

    document.getElementById("runDijkstraBtn").addEventListener("click", async () => {
        const area = document.getElementById("routeArea").value;
        const res = await apiGet(`/api/route?area=${encodeURIComponent(area)}`);
        document.getElementById("dijkstraOutput").textContent = JSON.stringify(res, null, 2);
    });

    document.getElementById("runMstBtn").addEventListener("click", async () => {
        const res = await apiGet("/api/mst");
        document.getElementById("mstOutput").textContent = JSON.stringify(res, null, 2);
    });

    document.getElementById("runHuffmanBtn").addEventListener("click", async () => {
        const res = await apiPostForm("/api/huffman", {
            text: document.getElementById("huffmanInput").value
        });
        document.getElementById("huffmanOutput").textContent = JSON.stringify(res, null, 2);
    });
});
