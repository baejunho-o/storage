import tkinter

tk = tkinter.Tk()

def click():
    print("성공입니다.")
tk.title("hi")
tk.geometry("500x500+500+150")
tk.resizable(False,False)
label = tkinter.Label(tk,text="test")
label.pack()
button = tkinter.Button(tk,text="button",command=click)
button.pack()
entry = tkinter.Entry(tk)
entry.pack()
tk.mainloop()