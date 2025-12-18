public class ExpiringAdapter extends RecyclerView.Adapter<ExpiringAdapter.ViewHolder> {

    Context context;
    List<InventoryItem> list;

    public ExpiringAdapter(Context context, List<InventoryItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_expiring, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        InventoryItem item = list.get(position);

        h.name.setText(item.getName());

        int daysLeft = item.getDaysLeft();
        h.days.setText(daysLeft + (daysLeft == 1 ? " Day" : " Days"));

        // 🔴🟡🟢 COLOR LOGIC
        if (daysLeft <= 1) {
            h.days.setBackgroundResource(R.drawable.bg_days_red);
        } else if (daysLeft <= 3) {
            h.days.setBackgroundResource(R.drawable.bg_days_yellow);
        } else {
            h.days.setBackgroundResource(R.drawable.bg_days_green);
        }

        h.use.setOnClickListener(v ->
                Toast.makeText(context,
                        "Used: " + item.getName(),
                        Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, days;
        Button use;

        ViewHolder(View v) {
            super(v);
            name = v.findViewById(R.id.tvItemName);
            days = v.findViewById(R.id.tvDaysLeft);
            use = v.findViewById(R.id.btnUse);
        }
    }
}
