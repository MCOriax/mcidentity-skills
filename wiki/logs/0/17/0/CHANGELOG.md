# Changelog: 0.17.0

**Released:** 2026-12-26

You can ask an AI about skills, and MCLibs keeps the settings in a database that all your servers can share.

## Added

- `/skill ask <text>` asks the AI one question, and `/skill chat [text]` starts a conversation until you type `exit`. The AI gets only the tools of MCIdentitySkills you may use yourself, so an answer costs few tokens. They need MCAgents and MCAgentsChat.
- The AI can change the settings of MCIdentitySkills for you, if you have `mcoriax.mcidentity.skill.command.settings`. It never gets a password, token or key: you type it in the chat when you are asked, and it is stored encrypted.

## Changed

- There is no `config.yml` any more. MCLibs keeps the settings in a database, so servers that share it have the same settings. Your old file moves there by itself at the next start.
- When MCLibs uses a shared database that MCIdentitySkills supports, MCIdentitySkills keeps its data there too, unless you set `database.type`.

## Upgrading

Update MCLibs to 0.9.0 first, and MCAgents to 9.0.0 and MCAgentsChat to 0.14.0 if you use them. Stop the server, replace the jars and start it.

The nodes `mcoriax.mcidentity.skill.command.ask` and `mcoriax.mcidentity.skill.command.chat` belong to everyone, and `mcoriax.mcidentity.skill.command.settings` belongs to operators.
