# Node Class Contract

## Purpose

Define what each explorer node class must declare.

## Node Class Fields

Each node class declares:

- kind;
- label/icon rules;
- allowed parent kinds;
- allowed child kinds;
- CRUD commands;
- editor surface type;
- editor toolbar command ids;
- explorer context menu command ids;
- supported secondary selection kinds;
- secondary side bar renderer;
- empty/error states.

## Rules

- Every explorer node class has an editor surface.
- Primary commands must be available from both context menu and editor toolbar.
- Surface type is not activity type.
- Graph surface is one editor surface option.
- Node class decides surface type.
## Editor Surface Binding

Node class chooses one editor surface type.

Allowed initial values:

- graph;
- code;
- table;
- form-details.

The surface declares secondary selection kinds and validation target mappings.
