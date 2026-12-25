# Client editing workflows

`ClientEditingWorkflow` retains one editor and save path per document while presenting several documents and task views in one native settings window. File, native settings, and Controls bindings keep their own sources and application rules. Separate workflows create independent actors and still enforce the owners' revision and conflict checks.

## Declaration and entry

File, registered-native and keybinding factories expose `form(title)`. File/native forms also accept existing presentation declarations; file forms can borrow explicit reference-source bindings. These declarations open no editor, read no source and initialize no file. Availability suppliers must read cached local state. READY means the owner can be opened, not that its saved data has been validated or its domain effects are active.

A workspace may contain zero to 32 documents. A Home page, declared custom view, or contributed action does not require an unused settings owner. The standard presentation supplies Home; a presentation without Home needs an actual declared destination. Missing document links still refuse rather than creating an editor. Placements and reference tasks retain their real owner requirements. Loaded-resource views use the same workflow context, graphics budget, and retirement path without admitting a synthetic draft or writer.

Construct the workflow on the native client thread after registering its actual owners. [WorkflowExample](../../examples/native/src/main/java/example/re_form/WorkflowExample.java) supplies four owners, their forms, and the real loader entry without an addon executor, codec, shadow file, or custom transport. A consumer can return this workflow from its registered native configuration factory; re:form does not replace an existing menu implicitly.

### Running-world forms

`IntegratedSettings.form(title, route, permission, definition, options)` declares a composed form bound to the current local integrated host. Its initial availability observes the host, world, connection and exact admitted definition. Selecting the form admits a real local presentation on the server thread and borrows it for a retained native editor. `openEditor(route)` lets a composed caller await that admission without blocking the client thread. Existing immediate forms still support `editor(route)`. Host replacement, lost permission, connection closure and workflow shutdown retire the borrowed view. Installation defaults and running-world policies belong to distinct workflows even when they use the same logical document IDs.

The shared root remains visible while asynchronous admission is pending. Its presence does not mean that the selected editor exists yet. Await `openEditor(route)`, or observe `DocumentState.opened()` before requesting that retained editor. Actor readiness and the mounting of a particular native field remain separate checks. A synchronous `editor(route)` call cannot replace pending host admission with an empty editor or block the client thread.

### Responsive task presentation

See [responsive task presentation](workspace-tasks.md#responsive-task-presentation).

### Registered catalogue tasks

See [registered catalogue tasks](workspace-tasks.md#registered-catalogue-tasks).

### Operation actions and captured inspection

See [operation actions and captured inspection](workspace-tasks.md#operation-actions-and-captured-inspection).

### Retained import review

See [retained import review](workspace-tasks.md#retained-import-review).

### Retained conflict review

See [retained conflict review](workspace-tasks.md#retained-conflict-review).

### Retained operation inspection

See [retained operation inspection](workspace-tasks.md#retained-operation-inspection).

## Select content from one document

A `ClientWorkflowLayout.Placement` declares its route, navigation identity, and one `FormSelection`. Content selection changes the visible page while retaining the original document, editor, complete draft, input bindings, and writer. It does not create a save scope.

A group uses `GroupNavigation.GROUPED` by default, showing its categories and placement destinations. Use `group.withNavigation(ClientWorkflowLayout.GroupNavigation.PAGE)` to expose the group's final category as one task page without a second placement row. Original placement IDs remain valid aliases, and selected fields and sections remain addressable beneath that page. Prefer a named category path when a task needs a stable public destination; an empty-path group's generated identity depends on its position in the layout.

A page contains only its own placements and actions. It cannot also be the parent of another group; use grouped navigation for that hierarchy. Independently declared empty-path groups also retain separate page contents and actions. Declared category IDs must be distinct from generated empty-group IDs; collisions refuse during layout construction. A typed link may temporarily reveal its page's selected content without changing the current filter, editor, or document-wide save scope. Search, breadcrumbs, Back, and Forward use the visible page and its original field/section targets. Applications choose their task structure; no mod or host wrapper is required.

| Selector                                           | Visible content                                                                |
| -------------------------------------------------- | ------------------------------------------------------------------------------ |
| `new FormSelection.All()`                          | The complete original form                                                     |
| `new FormSelection.Subtree(path)`                  | One real field and its descendants                                             |
| `new FormSelection.Section(target)`                | One declared `FormTarget.Section`, such as `group:selection` or `range:limits` |
| `new FormSelection.Fields(List.of(first, second))` | The exact field anchors and their descendants, in the form's authored order    |

`Fields` accepts one to 128 distinct non-root anchors. It rejects duplicate or ancestor/descendant overlaps within that declaration; use `All` for the root. Each anchor includes its original structured or defaulted payload. Section identities come from the form presentation rather than fabricated data paths. Missing declarations refuse; an inactive or unavailable value keeps its actual state instead of substituting another field.

Complete selected groups reach the original `ClientFormOptions.withSection` composition with their canonical field parts. A partial group retains only the selected ordinary fields and cannot force a complete custom section with missing members. A partial range uses its selected ordinary fields without a complete-range box. Existing `Subtree` selections retain their direct-node composition and do not acquire an enclosing sibling group.

Placements for the same owner on one page share physical fields. Overlapping aliases in the same content box project once. Content boxes, including unboxed fields, must remain contiguous; assigning overlapping fields to different boxes refuses before mounting. A workflow `Placement.inSection(...)` supplies an outer content box; it does not select a generated form section.

Search, reveal, navigation, and page filters use selected membership. A link to the placement's own field or section anchor uses that declared placement for breadcrumbs and history while retaining the actual focus and highlight target. A field link outside the current placement resolves to a declared placement containing that field, without adding the field to the current page. Navigation preserves the complete draft and the original source and lifetime checks. **Save**, history, Defaults, and owner-wide review still include fields hidden on another page. Keep operation IDs unique rather than copying an owner's Reload or Save action onto every placement.

### Migrate a field-only placement

The 0.9 API replaces the old `Optional<FieldPath>` record component with `FormSelection`; it does not provide the old `field()` accessor or record-pattern shape. Change `Optional.empty()` to `new FormSelection.All()`, and `Optional.of(path)` to `new FormSelection.Subtree(path)`. Read `selection()` where the caller inspects a placement. Use `Section` or `Fields` when the page needs richer content selection. Placement constructors retain their other arguments and meanings. `Group` also gains a `navigation` record component; its convenience constructors select `GROUPED`, while `withNavigation(PAGE)` explicitly selects one task page.

This is a source and binary API change, with no saved-data migration. Consumers using it require the 0.9 API and a reviewed runtime family; keeping an old 0.8 admission range does not make the new record compatible. Keep an engineering pin separate from runtime admission, and admit an unpublished candidate only through an exact qualified exception. See [runtime admission](runtime-admission.md).

## Workspace shell

See [workspace shell](workspace-navigation.md#workspace-shell).

### Typed destination links

See [typed destination links](workspace-navigation.md#typed-destination-links).

## Retained editors and navigation

See [retained editors and navigation](workspace-navigation.md#retained-editors-and-navigation).

## Independent child contexts

`workflow.openChild(parent -> createWorldScreen(parent))` opens a separate native context through the existing guarded host handoff. The parent must be the current open workflow before the factory runs and before handoff. A failed factory or self-child refusal leaves the parent mounted. Construct the child without changing the native screen inside the factory; the child uses the supplied parent for return navigation and retains its own context/permission admission.

The parent retains its original editors, drafts, Undo history, and presentation while the child is open. The child keeps its ordinary unsaved-close confirmation. Deliberately closing the child ends that child's history and returns to the retained parent; this is not a cross-context draft manager or a shared save scope. Different local and running-world sources may retain the same domain document ID in their separate workflows. Do not weaken the workflow's distinct-owner guard or change saved IDs to combine them. A raw native `setScreen` call does not substitute for the supported handoff.

The packaged native workflow probe includes failed/self-child and hidden-parent negatives, plus return to the exact existing invalid draft revision. The focused NeoForge 1.21.1 maintenance scene executes these cases; see [verification](verification.md#workspaces-and-navigation).

## Saving and closure

Each document submits through its existing owner. Saving Controls still writes Options; saving a registered native document still uses FML's serializer and callbacks. Saving one document neither saves nor clears another draft. Saved, effective, staged, refused and unknown results retain their existing meanings.

Normal workflow exit waits for known pending work and unreconciled results. This includes queued work started through the public actions API, using cached operation-scope accounting. Discard decisions check pending work again when confirmed; displaying a decision grants no later permission to retire an active editor. Retained drafts require an explicit Review changes, Discard draft or Keep editing decision. Review enters the explicit combined preflight described below; the decision itself performs no write. Per-document discard is available through that owner's secondary actions and has its own decision. Previously completed writes remain completed.

A close-blocking wait notice follows its actual pending-work guard. When that guard settles, the workspace removes that notice while retaining the operation result and unrelated feedback. Removing a wait notice does not reconcile an unknown effect, repeat a save, or change the close policy.

Workflow-owned close and discard decisions use a bounded body inside the same native root. They retain the original document or inspection beneath the decision; Keep editing and Escape restore it without another capture, validation, or write. Reflow preserves the actual decision focus and invalidates dismissed callbacks. The decision is transient in the current navigation context, rather than a new history visit or a second editor. `UnsavedChangesScreen` remains the standalone host of the same guarded callbacks for callers outside a workflow. A foreign decision is not automatically adopted from a matching title or document ID.

For an authored layout, **Review changes** offers its declared review groups and affected-document inspection without selecting a save scope implicitly. This picker retains the underlying destination and captured metadata; opening it is not a history visit or a fresh capture. Back and Forward still traverse the original destinations. **Back to settings** explicitly leaves that metadata context and returns to editing. Choosing a group or document enters its existing guarded review service; only a separate save action can write.

The decision names the affected opened documents and uses their cached state for its body, narration, and owner context. Aliases of one owner appear once in that list. The reading width comes from resolved theme metrics; the height comes from completed native row and action measurements. Small windows retain the same scrollable content and native targets. These layout passes use the same cached facts and callbacks, without opening another editor, reading a source, or checking a save twice.

The workflow owns editor lifetimes only. Closing it releases every entered editor, including after unexpected navigation away from a child or decision view. Actual game shutdown also closes managed workflows, even if their overview was never displayed. Forced `close()` is lifetime cleanup, not rollback or a promise to cancel an effect already entered. Owner shutdown and operation reconciliation retain their existing guarantees.

## Combined review and ordered saving

Review all documents explicitly enters every declared owner, including rows hidden by search. It waits for each newly admitted owner's actual initial-load operation before mounting the complete review; an unavailable baseline is reported rather than skipped or retried implicitly. It uses the same retained actors, checks clean documents without writing and selects edited documents for ordered submission. Unavailable, pending or conflicting owners cannot silently disappear from the reviewed vector. Acknowledged form input reconciles edits accepted through another view/service; genuinely refused local text remains retained and must be retried or explicitly reverted before combined review. The overload of `open` accepting `DocumentBatch.Validator` adds pure complete-candidate checks; typed values are selected through the actual registered definition instance. The default has no additional domain constraints.

In the API, `workflow.batchInspection()` exposes the current cached `DocumentBatch.Review`, selected document, and exact submission handle through `ClientBatchInspection`. These accessors require the client thread and current READ authority; they never admit another owner, refresh, submit, or apply. The Batch index follows the issued review's validated order. `DocumentBatch.documents()` reports declared membership only, which can differ from validated execution order. Highlighting a document changes presentation only. **Inspect fields** opens that entry's actual captured `DocumentReview`; returning restores the same Batch capture and selection.

`ClientDestination.BatchReview(scope)` and `BatchResult(scope, handle)` identify only this workflow's retained actual Batch and registered operation. They cannot construct a scope or start work. Bookmarks retain index/detail position, selected document, paging, disclosure, and focus, without carrying a source capability. Scope replacement and explicit retirement of a member invalidate its Batch views and results; a stale link reports Missing instead of reopening an owner. A reflow or return does not refresh a capture or repeat a write.

Complete capture and saving also check retained native input across every member, independently of WRITE authority and required-review policy. Rejected widget text cannot be replaced by a valid actor prefix or sibling edit. **Refresh complete review** is explicit; a refused refresh retains the previous capture and useful reason. The Batch result retains each owner's actual receipt, check-only outcome, and partial or unknown result. Earlier confirmed saves stay saved. Return to the affected owner to reconcile an uncertain write before retrying; the Batch view does not invent rollback or shared application.

A standalone `BatchReviewScreen` borrows that same service. Its optional `withFieldPresentations` supplies copied order/caption metadata for actual member IDs, and `withInputGuard` supplies cached frontend readiness, not authority. Declare these before logical borrowing or first mounting. The generated workflow supplies its actual forms' metadata and native-input guard automatically. Runtime qualification remains scoped to the exact candidates and native evidence in verification.

The native batch review retains its exact captured values, source and application metadata. Inspect fields opens that capture through the shared inspection view with backend and cross-document diagnostics; returning retains the batch and editor history. Later edits invalidate submission. Refresh repeats complete preflight. Save reviewed documents repeats backend checks and current authority before writing, then retains each owner's result in the displayed order. Clean Controls do not write Options. There is no cross-file atomicity or global source lock.

Submission result presents separate saved, staged, refused, unattempted and unknown outcomes through the shared operation view. Back leaves admitted work running; cancellation is explicit and drains entered writes. The overview retains the last batch review/result until a new review replaces it. Pending batch work prevents ordinary workflow or per-document discard; forced lifetime closure keeps actual effect results and offers no rollback. Reconciliation and application-only recovery remain with the relevant document.

[Document batches](batches.md) owns the service contracts and bounds. [Verification](verification.md) records the exact native evidence and its limits.

A native task wrapper accepts theme and task-presentation declarations before admission. When the workspace borrows its shared body, those declarations are sealed even though the wrapper itself was never displayed. Later `withTheme` and `withTaskPresentation` calls fail instead of silently changing an unused wrapper. A standalone host seals these declarations at native mounting as before.

In the workflow, **Document actions** borrows the original owner's callbacks inside the retained root. Its whole-document scope includes settings outside the visible section. Opening this transient menu is not a history visit, source read, validation, or write. The stable header, navigation, editor, draft, and input selection remain owned by the workspace. **Back to settings**, Up, or selecting a destination returns through that same owner; starting an action first returns to its current generated controls and then invokes the original guarded callback. Native reflow invalidates old controls. A genuinely foreign or standalone form retains the native auxiliary host.
