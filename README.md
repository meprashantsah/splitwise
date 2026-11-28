# splitwise
Production grade splitwise application. This is mainly for me to practice payment service interagarion in scale

# spring.threads.virtual.enabled
### This is the big performance setting.Normally Tomcat has a pool of about 200 platform threads, and each one is a real OS thread costing around 1 MB of memory.When a thread waits on the database or the Razorpay API, it sits blocked, doing nothing but still occupied.Once all 200 are busy, request 201 waits in line.
### Virtual threads are lightweight threads managed by the JVM. You can have millions of them. When one blocks on I/O, the JVM unmounts it, and the underlying OS thread goes off to run other work. So every request gets its own virtual thread, and waiting becomes nearly free.
### The side effect is that the bottleneck moves from threads to database connections. That's why the Hikari settings below matter.

