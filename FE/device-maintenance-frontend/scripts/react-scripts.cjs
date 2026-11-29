const path = require("node:path");
const { spawnSync } = require("node:child_process");

// CRA launches child Node processes. Keep symlink resolution consistent in all of
// them so npm/pnpm layouts do not load two copies of the React ESLint plugin.
const nodeOptions = [process.env.NODE_OPTIONS || "", "--preserve-symlinks", "--preserve-symlinks-main"].join(" ").trim();
const result = spawnSync(process.execPath, [
  path.join(__dirname, "../node_modules/react-scripts/bin/react-scripts.js"),
  ...process.argv.slice(2),
], { stdio: "inherit", env: { ...process.env, NODE_OPTIONS: nodeOptions }, windowsHide: true });

if (result.error) console.error(result.error.message);
process.exit(result.status ?? 1);
