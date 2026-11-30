#!/usr/bin/env bash
# Prepares a trial branch for one task and prints the prompt to paste into the agent.
#   usage: bash docs/agent-trial/start-task.sh T03 a
# The branch name contains only the task id and a neutral letter, so the later review stays blind.
# The trial kit (tasks, scoring, answer keys) is removed from the branch so the agent cannot read it.
set -euo pipefail

task="${1:?task id, e.g. T03}"
code="${2:?neutral code letter from results.csv, e.g. a}"
kit="docs/agent-trial"
task_file=$(ls "$kit"/tasks/"$task"-*.md 2>/dev/null | head -1)
[[ -n "$task_file" ]] || { echo "Unknown task $task" >&2; exit 1; }
git diff --quiet && git diff --cached --quiet || { echo "Working tree not clean." >&2; exit 1; }

prompt=$(awk '/^```text$/{f=1;next} /^```$/{if(f){exit}} f' "$task_file")
base="${TRIAL_BASE:-origin/main}"  # override only when testing the kit itself
git fetch -q origin main
git checkout -q -B "trial/$task-$code" "$base"

if [[ "$task" == "T10" ]]; then
  bash "$kit/t10-inject-defects.sh"
fi
git rm -rq "$kit"
git commit -qam "trial: $task baseline"

out="$(git rev-parse --show-toplevel)/target/trial-prompt-$task.txt"
mkdir -p "$(dirname "$out")"
printf '%s\n' "$prompt" > "$out"
echo "Branch trial/$task-$code ready. Prompt saved to $out (target/ is git-ignored):"
echo "------------------------------------------------------------------"
printf '%s\n' "$prompt"
echo "------------------------------------------------------------------"
echo "Start the timer now, open a NEW agent session and paste the prompt."
