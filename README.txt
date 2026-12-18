MUTHOBHAT | মুঠোভাত
Offline event food planning for Bangladesh

ECLIPSE
Use Eclipse IDE for Java Developers with a full desktop JDK 17 or newer.
File > Import > General > Existing Projects into Workspace.
Select archive file > choose Muthobhat.zip > tick Muthobhat > Finish.
Open src > main > Main.java and choose Run As > Java Application.
For a missing JRE, set Preferences > Java > Installed JREs to your JDK.
No external libraries or database are required.

TRY IT
Calculate the example wedding. 400 adults and 100 children at 90 percent
attendance gives 450 expected guests. At 60 percent child servings and
5 percent extra, round up (400 + 100 x 0.60) x 0.90 x 1.05 to 435 portions.
This assumes every selected dish scales the same way. If each child needs
a whole roast piece, adjust its recipe or plan full portions.
Edit the recipe grid by double-clicking. Quantities use the row's unit per
100 adult portions. Use a decimal point. Prices and recipes are examples,
not live market data or complete catering specifications. Ingredient totals
exclude other costs. Recipe edits last for this session.
Save as new event stores a shopping report in .muthobhat under your user
home folder. Each save creates a separate record. Review opens the saved
report. Record results uses equivalent full portions for both cooked and
leftover food. Leftovers may be reused and are not necessarily discarded.
Save a second plan, then Ctrl-click two history rows and click Compare two.

CODE
main.Main starts Swing. ui.Planner handles screens and input.
model.Menu contains the sample recipes. service.Calculator scales ingredients
and calculates cost. service.EventStore reads and writes local events.

HOW TO FOLLOW THE CODE
1. Start at main/Main.java. It creates the window and adds ui/Planner.
2. Look for calculate() in Planner. It reads the form through compute().
3. model/GuestPlan keeps guest count and food portions separate.
4. service/Calculator adds each ingredient across selected dishes.
   For example, 15 kg rice for Kacchi plus 2 kg for Firni per 100
   portions means 17 x 435 / 100 = 73.95 kg for the example wedding.
5. ui/HistoryPanel records actual attendance and compares saved events.
   20 leftover portions out of 400 cooked gives 5 percent.
6. ui/PlannerPanel contains the common button, table and layout helpers.
