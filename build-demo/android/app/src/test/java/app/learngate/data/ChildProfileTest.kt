package app.learngate.data

import app.learngate.ui.screens.setup.ChildProfile
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ChildProfileTest {

    @Test
    fun `ChildProfile serializes to JSON correctly`() {
        val profile = ChildProfile(
            id = "abc123",
            name = "Alice",
            age = 8,
            blockedApps = setOf("com.instagram.android", "com.snapchat.android")
        )

        val obj = JSONObject()
        obj.put("id", profile.id)
        obj.put("name", profile.name)
        obj.put("age", profile.age)
        val appsArr = JSONArray()
        profile.blockedApps.forEach { appsArr.put(it) }
        obj.put("blockedApps", appsArr)

        assertEquals("abc123", obj.getString("id"))
        assertEquals("Alice", obj.getString("name"))
        assertEquals(8, obj.getInt("age"))
        assertEquals(2, obj.getJSONArray("blockedApps").length())
    }

    @Test
    fun `ChildProfile deserializes from JSON correctly`() {
        val json = """{"id":"xyz","name":"Bob","age":10,"blockedApps":["com.youtube"]}"""
        val obj = JSONObject(json)

        val apps = mutableSetOf<String>()
        val appsArr = obj.getJSONArray("blockedApps")
        for (i in 0 until appsArr.length()) apps.add(appsArr.getString(i))

        val profile = ChildProfile(
            id = obj.getString("id"),
            name = obj.getString("name"),
            age = obj.getInt("age"),
            blockedApps = apps
        )

        assertEquals("xyz", profile.id)
        assertEquals("Bob", profile.name)
        assertEquals(10, profile.age)
        assertEquals(setOf("com.youtube"), profile.blockedApps)
    }

    @Test
    fun `multiple children roundtrip JSON`() {
        val children = listOf(
            ChildProfile("a", "Alice", 8, setOf("app1")),
            ChildProfile("b", "Bob", 10, setOf("app1", "app2")),
            ChildProfile("c", "Carol", 6, emptySet())
        )

        val arr = JSONArray()
        for (child in children) {
            val obj = JSONObject()
            obj.put("id", child.id)
            obj.put("name", child.name)
            obj.put("age", child.age)
            val appsArr = JSONArray()
            child.blockedApps.forEach { appsArr.put(it) }
            obj.put("blockedApps", appsArr)
            arr.put(obj)
        }

        val jsonString = arr.toString()
        val parsed = JSONArray(jsonString)
        assertEquals(3, parsed.length())

        val first = parsed.getJSONObject(0)
        assertEquals("Alice", first.getString("name"))
        val third = parsed.getJSONObject(2)
        assertEquals(0, third.getJSONArray("blockedApps").length())
    }

    @Test
    fun `empty children list produces empty JSON array`() {
        val arr = JSONArray()
        assertEquals("[]", arr.toString())
        assertEquals(0, JSONArray("[]").length())
    }

    @Test
    fun `ChildProfile defaults have empty blockedApps`() {
        val profile = ChildProfile(id = "x", name = "Test", age = 7)
        assertTrue(profile.blockedApps.isEmpty())
    }
}
