"""Render the saved ChatGPT conversations as MkDocs pages."""

from pathlib import Path
import re

from mkdocs.structure.files import File


CONVERSATIONS = (
    ("spring-boot", "Spring Boot Interview Preparation", "6b105e16-6c9c-83ee-8eef-17149f25a64e"),
    ("spring-security-jwt", "Spring Security and JWT", "6b105c89-cd00-83e8-b1ae-ce5aefc3bd54"),
    ("junit-mockito", "JUnit and Mockito Masterclass", "6b105cde-645c-83e8-8a8c-fea01f4a3ac8"),
    ("java-multithreading", "Java Multithreading", "6b105f01-8ac8-83ee-ad4d-178a22f9a517"),
    ("mysql-query-practice", "MySQL Query Practice Plan", "6b105ebf-95cc-83ec-ad9a-67e414e362a0"),
    ("sql-interview-preparation", "SQL Interview Preparation", "6b105e86-633c-83ee-88c4-80668415608c"),
    ("microservices-masterclass", "Microservices Masterclass", "6b105742-1268-83ee-a770-85154382f537"),
    ("microservices-implementation", "Microservices Masterclass — Implementation", "6b105bc5-0740-83ec-a40e-3adfe32b7afb"),
    ("redis-caching", "Redis Caching Masterclass", "6b105bfc-d034-83e8-a468-25d223344e6d"),
    ("rabbitmq-kafka", "RabbitMQ and Kafka", "6b105c5f-8df8-83ec-b24a-abc444df7bf1"),
    ("docker-basics", "Docker Basics Roadmap", "6b105d49-56b4-83ee-9b94-59f0fa61cc7f"),
    ("ci-cd", "CI/CD Masterclass Roadmap", "6b105d6c-1b64-83ec-96a4-101ddf18c164"),
)
CHAT_ATTACHMENT = re.compile(r"\[([^\]\n]+)\]\(sandbox:/mnt/data/[^)\n]+\)")
EXPORTED_FENCE_ID = re.compile(r'^([ ]{0,3}(?:`{3,}|~{3,})[\w+.-]+)[ \t]+id="[^"\n]+"[ \t]*$', re.MULTILINE)
CODE_FENCE = re.compile(r"^ {0,3}(`{3,}|~{3,})([^\n]*)$", re.MULTILINE)
MESSAGE_BOUNDARY = "\n\n---\n\n"
MESSAGE_SPLIT = re.compile(r"\n\n---\n\n(?=## Message \d+ — (?:User|Assistant)\n)")


def transcript_directory(config):
    return Path(config.config_file_path).resolve().parent / "extract-notes" / "transcripts"


def render_transcript(transcript):
    transcript = CHAT_ATTACHMENT.sub(r"\1 *(chat attachment)*", transcript)
    transcript = EXPORTED_FENCE_ID.sub(r"\1", transcript)
    sections = MESSAGE_SPLIT.split(transcript)

    # A message may end with an unclosed fence. Close it before rendering the next message.
    for number, message in enumerate(sections[1:], start=1):
        open_fence = None
        for match in CODE_FENCE.finditer(message):
            fence, suffix = match.groups()
            if open_fence is None:
                open_fence = fence
            elif fence.startswith(open_fence) and not suffix.strip():
                open_fence = None
        if open_fence is not None:
            sections[number] = message.rstrip("\n") + f"\n{open_fence}"

    return MESSAGE_BOUNDARY.join(sections)


def on_files(files, *, config):
    directory = transcript_directory(config)
    menu = [{"Overview": "chatgpt/index.md"}]
    rows = []

    for slug, title, share_id in CONVERSATIONS:
        source = directory / f"{share_id}.md"
        if not source.is_file():
            continue

        raw = source.read_text(encoding="utf-8")
        _, _, transcript = raw.partition("\n")
        messages = re.search(r"^Messages: (\d+)$", transcript, re.MULTILINE)
        count = messages[1] if messages else "—"
        transcript = render_transcript(transcript)
        if slug == "microservices-implementation":
            header, *turns = MESSAGE_SPLIT.split(transcript)
            header = re.sub(r"\n\nMessages: \d+$", "", header)
            notes = []
            for turn in turns:
                label, _, body = turn.partition("\n")
                if label.endswith(" — Assistant"):
                    notes.append(body.lstrip("\n"))
            transcript = MESSAGE_BOUNDARY.join([header, *notes])
            count = len(notes)

        content = f"---\nhide:\n  - toc\n---\n\n# {title}\n{transcript}"
        page = f"chatgpt/{slug}.md"
        files.append(File.generated(config, page, content=content))
        for diagram in (directory / "diagrams" / share_id).glob("diagram-*.svg"):
            if diagram.is_file():
                asset = diagram.relative_to(directory).as_posix()
                files.append(File.generated(config, f"chatgpt/{asset}", abs_src_path=str(diagram)))
        menu.append({title: page})
        rows.append(f"| [{title}]({slug}.md) | {count} |")

    if not rows:
        config.nav = [entry for entry in config.nav if "ChatGPT" not in entry]
        return files

    overview = [
        "# ChatGPT Conversations",
        "",
        "Browse the saved interview preparation conversations. For topic summaries, practice questions, "
        "and labs, open [Technical Interview Prep](../technical-interview-prep/index.md).",
        "",
    ]
    overview.extend(["| Conversation | Messages |", "| --- | ---: |", *rows])

    files.append(File.generated(config, "chatgpt/index.md", content="\n".join(overview) + "\n"))
    for entry in config.nav:
        if "ChatGPT" in entry:
            entry["ChatGPT"] = menu
            break
    return files


def on_serve(server, *, config, builder):
    directory = transcript_directory(config)
    if directory.is_dir():
        server.watch(str(directory))
    return server
