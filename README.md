# Muthobhat · মুঠোভাত

Plan food for a wedding, milad or university lunch in Bangladesh. Estimate attendance and portions separately, combine ingredients across dishes and compare leftovers after the event.

## What you can do

| Screen | How to use it |
| --- | --- |
| **Event & menu** | Enter adults, children, attendance, child serving size, reserve and an optional BDT budget. Choose from six dishes. |
| **Recipes & prices** | Double-click a cell to adjust the local unit price or quantity per 100 adult portions. |
| **Shopping list** | Review combined quantities, subtotals and the budget difference. Save a snapshot for later. |
| **History & leftovers** | Review a report, enter attendance and leftover portions, or Ctrl-click two events to compare. |

![Wedding shopping list for 435 portions](docs/screenshots/shopping.png)

<details>
<summary>See the event, recipes and history screens</summary>

![Wedding inputs](docs/screenshots/event.png)
![Prices and recipe quantities](docs/screenshots/recipes.png)
![Two events with recorded leftovers](docs/screenshots/history.png)

</details>

## Run in Eclipse
 
![Eclipse Package Explorer and Main.java](docs/screenshots/eclipse.png)

1. Use a desktop JDK 17 or newer. In Eclipse select **File → Import → General → Existing Projects into Workspace**.
2. Select the repository root, or select **archive file** for the Eclipse ZIP. Choose **Muthobhat → Finish**.
3. Under src/main, right-click Main.java and choose **Run As → Java Application**.

Only the Java standard library is required. If Eclipse already contains a project called Muthobhat, use a fresh workspace to keep your copy intact.

## Try a wedding

1. Keep 400 adults and 100 children. Set attendance to 90%, child size to 60%, reserve to 5% and budget to BDT 200,000.
2. Keep Kacchi, Chicken roast, Borhani and Firni selected. Click **Calculate plan**. Expect 450 guests, 435 adult portions and BDT 189,775.88 in ingredients at the sample prices.
3. Check the rice line. Kacchi and firni use 15 and 2 kg per 100 portions, giving 73.95 kg in total.
4. Save the plan. Record 385 guests, 400 portions cooked and 20 left over. The leftover rate should be 5%. Reopen the app to check the saved event.

## How the code is organized

    src/
      main/     Main.java
      model/    GuestPlan.java, Menu.java
      service/  Calculator.java, EventStore.java
      ui/       Planner.java, PlannerPanel.java, HistoryPanel.java

GuestPlan weights children's portions before rounding. Calculator merges shared ingredients before working out costs. PlannerPanel supplies common Swing controls. EventStore writes one properties file per event under the user's home directory in .muthobhat.

## Limits

Prices and recipes are examples. Replace them with local values before shopping. Recipe edits last for one session. Saved reports keep their totals. The same portion factor applies to all dishes, so adjust whole pieces separately if every child gets one. Labour, fuel and delivery are excluded. Leftovers may be reused and do not necessarily represent waste.
