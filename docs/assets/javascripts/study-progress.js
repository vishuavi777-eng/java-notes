(function () {
  const STORAGE_PREFIX = "study-progress:";
  const PAGE_COMPLETE_PREFIX = "study-page-complete:";
  const PRACTICE_CONFIDENCE_PREFIX = "interview-practice-confidence:";
  const PRACTICE_LAST_QUESTION_KEY = "interview-practice:last-question";
  const BACKUP_PREFIXES = [
    STORAGE_PREFIX,
    PAGE_COMPLETE_PREFIX,
    PRACTICE_CONFIDENCE_PREFIX,
  ];
  const BACKUP_KEYS = [PRACTICE_LAST_QUESTION_KEY];
  const CONTENT_ROOTS = [
    "/java/",
    "/spring/",
    "/rest-api/",
    "/microservices/",
    "/redis-caching/",
    "/messaging/",
    "/genai/",
    "/docker-ci-cd/",
    "/sql-mysql/",
    "/dsa/",
    "/java-coding-problems/",
    "/design-patterns/",
    "/solid-principles/",
    "/backend-system-design/",
    "/interview-preparation/",
    "/behavioral-interview/",
  ];
  const TRACKER_PAGES = [
    { label: "Java", href: "java-progress/", group: "Java" },
    { label: "Spring Boot", href: "spring-boot-progress/", group: "Spring & Data" },
    { label: "REST API", href: "rest-api-progress/", group: "Spring & Data" },
    { label: "SQL / MySQL", href: "sql-mysql-progress/", group: "Spring & Data" },
    { label: "Microservices and Resilience4j", href: "microservices-progress/", group: "Distributed Systems" },
    { label: "Redis and Caching", href: "redis-caching-progress/", group: "Distributed Systems" },
    { label: "RabbitMQ and Kafka", href: "messaging-progress/", group: "Distributed Systems" },
    { label: "Design Patterns and SOLID", href: "design-patterns-solid-progress/", group: "Design & Coding" },
    { label: "Backend System Design", href: "backend-system-design-progress/", group: "Design & Coding" },
    { label: "DSA", href: "dsa-progress/", group: "Design & Coding" },
    { label: "Java Coding Problems", href: "java-coding-problems-progress/", group: "Design & Coding" },
    { label: "GenAI, LLM, RAG and Agentic AI", href: "genai-progress/", group: "AI & Delivery" },
    { label: "Docker, Jenkins and CI/CD", href: "docker-ci-cd-progress/", group: "AI & Delivery" },
    { label: "Interview Answers", href: "interview-answers-progress/", group: "Interview" },
  ];

  function pathFromUrl(url) {
    const path = url.pathname;
    if (path.endsWith("/index.html")) {
      return path.replace(/index\.html$/, "");
    }
    if (path.endsWith("/")) {
      return path;
    }

    const lastSegment = path.split("/").pop() || "";
    if (lastSegment.includes(".")) {
      return path;
    }

    return `${path}/`;
  }

  function currentPath() {
    return pathFromUrl(window.location);
  }

  function baseUrlForRelativeLinks(baseUrl) {
    const url = new URL(baseUrl || window.location.href);
    const lastSegment = url.pathname.split("/").pop() || "";

    if (!url.pathname.endsWith("/") && !lastSegment.includes(".")) {
      url.pathname = `${url.pathname}/`;
    }

    return url.href;
  }

  function keyFor(path, index, label) {
    return `${STORAGE_PREFIX}${path}:${index}:${label}`;
  }

  function pageCompleteKeyForPath(path) {
    return `${PAGE_COMPLETE_PREFIX}${path}`;
  }

  function pagePathAliases(path) {
    const aliases = new Set([path]);
    if (path.endsWith("/")) {
      aliases.add(`${path}index.html`);
    } else if (path.endsWith("/index.html")) {
      aliases.add(path.replace(/index\.html$/, ""));
    }

    CONTENT_ROOTS.forEach((root) => {
      const rootIndex = path.indexOf(root);
      if (rootIndex > 0) {
        const contentPath = path.slice(rootIndex);
        aliases.add(contentPath);
        if (contentPath.endsWith("/")) {
          aliases.add(`${contentPath}index.html`);
        } else if (contentPath.endsWith("/index.html")) {
          aliases.add(contentPath.replace(/index\.html$/, ""));
        }
      }
    });

    return Array.from(aliases);
  }

  function storedPageCompleteForPath(path) {
    for (const alias of pagePathAliases(path)) {
      const value = window.localStorage.getItem(pageCompleteKeyForPath(alias));
      if (value !== null) {
        return value;
      }
    }

    const aliases = pagePathAliases(path);
    for (let index = 0; index < window.localStorage.length; index += 1) {
      const key = window.localStorage.key(index);
      if (!key || !key.startsWith(PAGE_COMPLETE_PREFIX)) {
        continue;
      }

      const storedPath = key.slice(PAGE_COMPLETE_PREFIX.length);
      const storedAliases = pagePathAliases(storedPath);
      const hasSamePath = aliases.some((alias) => storedAliases.includes(alias));
      if (hasSamePath) {
        return window.localStorage.getItem(key);
      }
    }

    return null;
  }

  function isPageCompleteForPath(path) {
    return storedPageCompleteForPath(path) === "true";
  }

  function setPageCompleteForPath(path, value) {
    pagePathAliases(path).forEach((alias) => {
      window.localStorage.setItem(pageCompleteKeyForPath(alias), String(value));
    });
  }

  function labelFor(checkbox) {
    return checkbox.closest("li")?.textContent?.trim() || "";
  }

  function checkboxInfo(checkbox, index) {
    const linkedPagePath = linkedPagePathForCheckbox(checkbox);
    if (linkedPagePath) {
      return {
        key: pageCompleteKeyForPath(linkedPagePath),
        linkedPagePath,
      };
    }
    return {
      key: keyFor(currentPath(), index, labelFor(checkbox)),
      linkedPagePath: null,
    };
  }

  function linkedPagePathForCheckbox(checkbox, baseUrl) {
    const link = checkbox.closest("li")?.querySelector("a[href]");
    if (!link) {
      return null;
    }

    const href = baseUrl ? link.getAttribute("href") : link.href || link.getAttribute("href");
    if (!href || href.startsWith("#")) {
      return null;
    }

    const url = new URL(href, baseUrlForRelativeLinks(baseUrl));
    if (
      ["http:", "https:"].includes(url.protocol) &&
      url.origin !== window.location.origin
    ) {
      return null;
    }

    return pathFromUrl(url);
  }

  function isPageComplete() {
    return isPageCompleteForPath(currentPath());
  }

  function setPageComplete(value) {
    setPageCompleteForPath(currentPath(), value);
  }

  function percent(done, total) {
    if (!total) {
      return 0;
    }
    return Math.round((done / total) * 100);
  }

  function countCheckboxes(checkboxes) {
    const total = checkboxes.length;
    const done = Array.from(checkboxes).filter((box) => box.checked).length;
    return { done, total, percent: percent(done, total) };
  }

  function setCheckboxState(checkbox, checked) {
    checkbox.checked = checked;
    checkbox.toggleAttribute("checked", checked);
    checkbox.setAttribute("aria-checked", String(checked));
  }

  function makeProgressBar(value) {
    const bar = document.createElement("div");
    bar.className = "study-progress-bar";
    bar.innerHTML = `<span style="width: ${value}%"></span>`;
    return bar;
  }

  function upsertPagePanel(summary) {
    const article = document.querySelector(".md-content__inner");
    const firstHeading = article?.querySelector("h1");
    if (!article || !firstHeading || summary.total === 0) {
      document.querySelector(".study-progress-panel")?.remove();
      return;
    }

    let panel = article.querySelector(".study-progress-panel");
    if (!panel) {
      panel = document.createElement("section");
      panel.className = "study-progress-panel";
      firstHeading.insertAdjacentElement("afterend", panel);
    }

    const completeClass = summary.done === summary.total ? " is-complete" : "";
    panel.className = `study-progress-panel${completeClass}`;
    panel.innerHTML = `
      <div class="study-progress-panel__header">
        <strong>Study Progress</strong>
        <span>${summary.done}/${summary.total} complete (${summary.percent}%)</span>
      </div>
    `;
    panel.appendChild(makeProgressBar(summary.percent));
  }

  function upsertPageCompleteButton() {
    const article = document.querySelector(".md-content__inner");
    const firstHeading = article?.querySelector("h1");
    const shouldHide =
      document.body.dataset.mdPageComplete === "false" ||
      document.body.dataset.hidePageComplete === "true" ||
      document.querySelector("[data-hide-page-complete='true']") ||
      currentPath().includes("/study-tracker/");
    if (!article || !firstHeading || shouldHide) {
      article?.querySelector(".study-page-complete-panel")?.remove();
      return;
    }

    let panel = article.querySelector(".study-page-complete-panel");
    if (!panel) {
      panel = document.createElement("section");
      panel.className = "study-page-complete-panel";
      firstHeading.insertAdjacentElement("afterend", panel);
    }

    const completed = isPageComplete();
    panel.classList.toggle("is-complete", completed);
    panel.innerHTML = `
      <div>
        <strong>${completed ? "✓ Page completed" : "Page not completed"}</strong>
        <p>${completed ? "You marked this topic as finished." : "Mark this after you can explain this topic without reading."}</p>
      </div>
      <button type="button" class="study-page-complete-button">
        ${completed ? "Mark incomplete" : "Mark page complete"}
      </button>
    `;

    const button = panel.querySelector("button");
    button.addEventListener("click", () => {
      setPageComplete(!isPageComplete());
      upsertPageCompleteButton();
      updateNavigationPageStatus();
    });
  }

  function updateListStyles(checkboxes) {
    checkboxes.forEach((checkbox) => {
      const item = checkbox.closest("li");
      if (!item) {
        return;
      }
      item.classList.toggle("study-task-complete", checkbox.checked);
    });
  }

  function clearSectionBadges() {
    document
      .querySelectorAll(".study-section-status")
      .forEach((badge) => badge.remove());
  }

  function updateSectionBadges() {
    clearSectionBadges();

    const article = document.querySelector(".md-content__inner");
    if (!article) {
      return;
    }

    const headings = Array.from(article.querySelectorAll("h2")).filter(heading => !heading.closest(".study-dashboard"));
    headings.forEach((heading) => {
      const boxes = [];
      let node = heading.nextElementSibling;

      while (node && node.tagName !== "H2") {
        boxes.push(...node.querySelectorAll?.("input[type='checkbox']"));
        node = node.nextElementSibling;
      }

      if (!boxes.length) {
        return;
      }

      const summary = countCheckboxes(boxes);
      const badge = document.createElement("span");
      badge.className = "study-section-status";
      badge.textContent =
        summary.done === summary.total
          ? `✓ ${summary.percent}%`
          : `${summary.percent}%`;
      badge.title = `${summary.done}/${summary.total} complete`;
      heading.appendChild(badge);
      heading.classList.toggle("study-section-complete", summary.done === summary.total);
    });
  }

  function refreshPageProgress() {
    const checkboxes = document.querySelectorAll(
      ".md-content input[type='checkbox']"
    );
    const summary = countCheckboxes(checkboxes);

    updateListStyles(checkboxes);
    updateSectionBadges();
    upsertPagePanel(summary);
    upsertPageCompleteButton();
    updateNavigationPageStatus();
  }

  function updateNavigationPageStatus() {
    const activeLinks = document.querySelectorAll(
      ".md-nav__link--active, .md-tabs__link--active"
    );

    activeLinks.forEach((link) => {
      link.classList.toggle("study-page-nav-complete", isPageComplete());
    });
  }

  function enableCheckboxes() {
    const checkboxes = document.querySelectorAll(
      ".md-content input[type='checkbox']"
    );

    checkboxes.forEach((checkbox, index) => {
      const info = checkboxInfo(checkbox, index);
      const key = info.key;
      const savedValue = info.linkedPagePath
        ? storedPageCompleteForPath(info.linkedPagePath)
        : window.localStorage.getItem(key);
      checkbox.dataset.studyProgressKey = key;

      checkbox.disabled = false;
      checkbox.removeAttribute("disabled");
      checkbox.style.cursor = "pointer";

      const item = checkbox.closest("li");
      if (item) {
        item.style.cursor = "pointer";
      }

      if (savedValue !== null) {
        setCheckboxState(checkbox, savedValue === "true");
      }

      if (!checkbox.dataset.studyProgressBound) {
        checkbox.dataset.studyProgressBound = "true";
        checkbox.addEventListener("change", () => {
          const latestInfo = checkboxInfo(checkbox, index);
          if (latestInfo.linkedPagePath) {
            setPageCompleteForPath(latestInfo.linkedPagePath, checkbox.checked);
          } else {
            window.localStorage.setItem(latestInfo.key, String(checkbox.checked));
          }
          document
            .querySelectorAll(`input[data-study-progress-key="${CSS.escape(latestInfo.key)}"]`)
            .forEach((relatedCheckbox) => {
              setCheckboxState(relatedCheckbox, checkbox.checked);
            });
          refreshPageProgress();
          renderTrackerDashboard();
        });
      }
    });

    refreshPageProgress();
  }

  function parseRemoteCheckboxes(html, path, pageUrl) {
    const doc = new DOMParser().parseFromString(html, "text/html");
    return Array.from(doc.querySelectorAll(".md-content input[type='checkbox']")).map(
      (checkbox, index) => {
        const linkedPagePath = linkedPagePathForCheckbox(checkbox, pageUrl);
        if (linkedPagePath) {
          return { key: pageCompleteKeyForPath(linkedPagePath), done: isPageCompleteForPath(linkedPagePath) };
        }

        const label = checkbox.closest("li")?.textContent?.trim() || "";
        const savedValue = window.localStorage.getItem(keyFor(path, index, label));
        return { key: keyFor(path, index, label), done: savedValue === "true" };
      }
    );
  }

  // Dashboard counts unique completion keys, not repeated checklist rows.
  function summarizeUnique(items) {
    const unique = new Map(items.map(item => [item.key, item.done]));
    const total = unique.size;
    const done = Array.from(unique.values()).filter(Boolean).length;
    return { done, total, percent: percent(done, total) };
  }

  async function trackerSummary(page) {
    const url = new URL(page.href, window.location.href);
    const path = pathFromUrl(url);
    const response = await fetch(url.pathname);
    if (!response.ok) throw new Error("Tracker page unavailable");
    const html = await response.text();
    const items = parseRemoteCheckboxes(html, path, url.href);
    if (!items.length) throw new Error("Tracker page has no checklist");
    return { ...page, ...summarizeUnique(items), items, url: url.pathname };
  }

  function isTrackerOverview() {
    return /\/study-tracker\/(?:index\.html)?$/.test(window.location.pathname);
  }

  function isBackupKey(key) {
    return BACKUP_KEYS.includes(key) || BACKUP_PREFIXES.some((prefix) => key.startsWith(prefix));
  }

  function collectProgressBackup() {
    const items = {};
    for (let index = 0; index < window.localStorage.length; index += 1) {
      const key = window.localStorage.key(index);
      if (key && isBackupKey(key)) {
        items[key] = window.localStorage.getItem(key);
      }
    }

    return {
      app: "vishwambhar-java-notes",
      type: "study-progress-backup",
      version: 1,
      exportedAt: new Date().toISOString(),
      itemCount: Object.keys(items).length,
      items,
    };
  }

  function backupFileName() {
    const date = new Date().toISOString().slice(0, 10);
    return `java-notes-progress-${date}.json`;
  }

  function downloadProgressBackup() {
    const backup = collectProgressBackup();
    const blob = new Blob([JSON.stringify(backup, null, 2)], {
      type: "application/json",
    });
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = backupFileName();
    document.body.appendChild(link);
    link.click();
    link.remove();
    URL.revokeObjectURL(url);
    return backup.itemCount;
  }

  function validBackupItems(data) {
    if (!data || typeof data !== "object" || !data.items || typeof data.items !== "object") {
      throw new Error("Invalid backup file.");
    }

    return Object.entries(data.items).filter(([key, value]) => {
      return typeof key === "string" && isBackupKey(key) && typeof value === "string";
    });
  }

  function restoreProgressBackup(data) {
    const items = validBackupItems(data);
    items.forEach(([key, value]) => {
      window.localStorage.setItem(key, value);
    });
    return items.length;
  }

  function setBackupMessage(panel, message, tone) {
    const output = panel.querySelector(".study-backup-panel__message");
    output.textContent = message;
    output.className = `study-backup-panel__message ${tone ? `is-${tone}` : ""}`;
  }

  function renderBackupPanel() {
    if (!isTrackerOverview()) {
      return;
    }

    const article = document.querySelector(".md-content__inner");
    const firstHeading = article?.querySelector("h1");
    if (!article || !firstHeading) {
      return;
    }

    let panel = article.querySelector(".study-backup-panel");
    if (!panel) {
      panel = document.createElement("section");
      panel.className = "study-backup-panel";
      firstHeading.insertAdjacentElement("afterend", panel);
    }

    panel.innerHTML = `
      <div>
        <strong>Progress Backup</strong>
        <p>Export your study tracker and interview practice progress, or import it on another browser.</p>
      </div>
      <div class="study-backup-panel__actions">
        <button type="button" data-backup-action="export">Export Progress</button>
        <label>
          Import Progress
          <input type="file" accept="application/json,.json" data-backup-action="import" />
        </label>
      </div>
      <p class="study-backup-panel__message" aria-live="polite"></p>
    `;

    panel.querySelector("[data-backup-action='export']").addEventListener("click", () => {
      const count = downloadProgressBackup();
      setBackupMessage(panel, `Exported ${count} progress items.`, "success");
    });

    panel.querySelector("[data-backup-action='import']").addEventListener("change", async (event) => {
      const file = event.target.files?.[0];
      if (!file) {
        return;
      }

      try {
        const text = await file.text();
        const data = JSON.parse(text);
        const count = restoreProgressBackup(data);
        setBackupMessage(panel, `Imported ${count} progress items. Refreshing view...`, "success");
        enableCheckboxes();
        renderTrackerDashboard();
      } catch (error) {
        setBackupMessage(panel, "Import failed. Please select a valid progress backup JSON file.", "error");
      } finally {
        event.target.value = "";
      }
    });
  }

  let dashboardGeneration = 0;
  async function renderTrackerDashboard() {
    const generation = ++dashboardGeneration;
    if (!isTrackerOverview()) return;
    const article = document.querySelector(".md-content__inner");
    const firstHeading = article?.querySelector("h1");
    if (!article || !firstHeading) return;
    let dashboard = article.querySelector(".study-dashboard");
    if (!dashboard) {
      dashboard = document.createElement("section");
      dashboard.className = "study-dashboard";
      dashboard.setAttribute("aria-label", "Progress by learning track");
      firstHeading.insertAdjacentElement("afterend", dashboard);
    }
    dashboard.innerHTML = '<p role="status">Loading progress...</p>';
    const results = await Promise.allSettled(TRACKER_PAGES.map(trackerSummary));
    if (generation !== dashboardGeneration || !dashboard.isConnected || !isTrackerOverview()) return;
    const summaries = results.flatMap((result, index) =>
      result.status === "fulfilled" ? [result.value] : [{
        ...TRACKER_PAGES[index],
        url: new URL(TRACKER_PAGES[index].href, window.location.href).pathname,
        unavailable: true, items: []
      }]);
    const available = summaries.filter(item => !item.unavailable);
    const overall = summarizeUnique(available.flatMap(item => item.items));
    const partial = summaries.some(item => item.unavailable);
    dashboard.innerHTML = `
      <div class="study-dashboard__summary">
        <strong>${partial ? "Available progress (partial)" : "Unique topics completed"}</strong>
        <span>${overall.done}/${overall.total} (${overall.percent}%)</span>
      </div>`;
    dashboard.appendChild(makeProgressBar(overall.percent));
    if (partial) {
      const warning = document.createElement("p");
      warning.textContent = "Some trackers could not load. Open them directly or refresh; saved progress is unchanged.";
      dashboard.appendChild(warning);
    }
    for (const group of new Set(summaries.map(item => item.group))) {
      const members = summaries.filter(item => item.group === group);
      const summary = summarizeUnique(members.flatMap(item => item.items));
      const section = document.createElement("section");
      section.className = "study-dashboard__group";
      const heading = document.createElement("h2");
      heading.className = "study-dashboard__group-title";
      heading.textContent = `${group} · ${summary.done}/${summary.total}${members.some(item => item.unavailable) ? " (partial)" : ""}`;
      section.appendChild(heading);
      const grid = document.createElement("div");
      grid.className = "study-dashboard__grid";
      for (const item of members) {
        const card = document.createElement("a");
        card.className = !item.unavailable && item.done === item.total && item.total > 0
          ? "study-dashboard-card is-complete" : "study-dashboard-card";
        card.href = item.url;
        card.innerHTML = `
          <span class="study-dashboard-card__title">${item.label}</span>
          <span class="study-dashboard-card__value">${item.unavailable
            ? "Open tracker" : `${item.done}/${item.total} (${item.percent}%)`}</span>`;
        if (!item.unavailable) card.appendChild(makeProgressBar(item.percent));
        grid.appendChild(card);
      }
      section.appendChild(grid);
      dashboard.appendChild(section);
    }
  }

  function initStudyProgress() {
    enableCheckboxes();
    upsertPageCompleteButton();
    updateNavigationPageStatus();
    renderBackupPanel();
    renderTrackerDashboard();
  }

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", initStudyProgress);
  } else {
    initStudyProgress();
  }

  if (window.document$ && typeof window.document$.subscribe === "function") {
    window.document$.subscribe(initStudyProgress);
  }
})();
