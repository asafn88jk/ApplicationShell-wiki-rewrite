# Workbench Runtime

## Purpose

Define frontend runtime pieces exposed to shell components and contributions.

## Baseline Pieces

- `WorkbenchRuntimeProvider`
- `WorkbenchContext`
- `WorkbenchContribution`
- registries
- services
- shell store
- typed event bus

## Context Shape

Runtime context should provide:

- runtime id;
- activity registry;
- explorer registry;
- content registry;
- command registry;
- command service;
- content service;
- selection service;
- event bus;
- shell store.

## Shell Usage

Shell components use runtime to:

- list activities;
- resolve current explorer;
- resolve current content;
- render commands;
- execute commands;
- update primary and secondary selection;
- listen for shell events.

## Contribution Usage

Contributions register activities, explorers, content, and commands. They do not replace shell frame components.

Components are not registered one by one. Registered renderers are entrypoints; internal components stay local or shared UI.
