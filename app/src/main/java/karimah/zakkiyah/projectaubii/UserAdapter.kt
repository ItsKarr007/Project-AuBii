package karimah.zakkiyah.projectaubii

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class UserAdapter(
    private val context: Context,
    private val list: MutableList<User>
) : BaseAdapter() {

    override fun getCount(): Int = list.size

    override fun getItem(position: Int): User = list[position]

    override fun getItemId(position: Int): Long = list[position].id.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)

        val text1 = view.findViewById<TextView>(android.R.id.text1)
        val text2 = view.findViewById<TextView>(android.R.id.text2)

        val user = list[position]

        text1.text = user.name

        val detail = "${user.role} • ${user.jenjang} ${user.kelas} • ${user.status}"
        text2.text = detail

        return view
    }
}