package com.example.contact;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
public class MyAdapter extends RecyclerView.Adapter<MyAdapter.MyViewHolder> {

    private Context context;
    private ArrayList<String> name_id, email_id, phone_id, branch_id, empId_id;

    public MyAdapter(Context context, ArrayList<String> name_id, ArrayList<String> email_id,
                     ArrayList<String> phone_id, ArrayList<String> branch_id, ArrayList<String> empId_id) {
        this.context = context;
        this.name_id = name_id;
        this.email_id = email_id;
        this.phone_id = phone_id;
        this.branch_id = branch_id;
        this.empId_id = empId_id;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.userentry, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.name_id.setText(name_id.get(position));
        holder.email_id.setText(email_id.get(position));
        holder.phone_id.setText(phone_id.get(position));
        holder.branch_id.setText(branch_id.get(position));
        holder.empId_id.setText(empId_id.get(position));
    }

    @Override
    public int getItemCount() {
        return empId_id.size();
    }

    public class MyViewHolder extends RecyclerView.ViewHolder {
        TextView name_id, email_id, phone_id, branch_id, empId_id;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            name_id = itemView.findViewById(R.id.textname);
            email_id = itemView.findViewById(R.id.textemail);
            phone_id = itemView.findViewById(R.id.textphone);
            branch_id = itemView.findViewById(R.id.textbranch);
            empId_id = itemView.findViewById(R.id.textempId);
        }
    }


}
