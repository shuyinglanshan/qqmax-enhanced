package com.tencent.qqlitepro.http;

/* JADX INFO: loaded from: classes.dex */
public final class QqKernel {
    public static final java.lang.String AT_ALL_TOKEN = "{@All}";
    public static final java.lang.String AT_TOKEN = "{@Sender}";
    private static final long BULLETIN_CACHE_TTL_MS = 300000;
    private static final int BULLETIN_PREFETCH_MAX = 4;
    private static final long GROUP_LIST_TIMEOUT_MS = 8000;
    public static final long OFFICIAL_GROUP_CODE = 801524531;
    private static final long ROLE_TTL_MS = 60000;
    private static final long SELF_CACHE_TTL_MS = 60000;
    private static final int TEMP_CHAT_KERNEL_CHAT_TYPE = 100;
    private static final int TEMP_CHAT_LIST_TYPE_NORMAL = 1;
    private static final java.lang.String TEMP_CHAT_PREF = "qqlitepro_temp_chat";
    private static final java.lang.String TEMP_CHAT_PREF_KEY = "known";
    private static final int TEMP_CHAT_RENDER_CHAT_TYPE = 1;
    private static final long TEMP_CHAT_RESTORE_MAX_WAIT_MS = 60000;
    /** 邮箱卡片图标（144x144 PNG, base64）。内嵌避免资源/ assets 跨进程问题 */
    private static final String MAIL_ICON_B64 =
            "iVBORw0KGgoAAAANSUhEUgAAAJAAAACQCAYAAADnRuK4AABHgElEQVR4nO29fbBty1Ef9utZa+9zzv183x9C6ElCEuBIZSuuisum" +
            "8uEKScB2bBxjY+xK7JCYlC2SEBKbIIMdCNhxKOMUNhiD+XRkwEUcm6rYFUgoO1TFVaQsKgGEpCeQnoQ+3ue977537z3n7LW688d0" +
            "9/TMmrXPPlfiP6buuXvvtWbN9Mz0dP+6p2cWvfovBhEIGAwkAJT/BPpHAJDKdyJIAmQQCABG/oyJiAAAU8rPzCIA5etsuYkgiTBJ" +
            "vkJ6zZKQ/qGfuL3XySuEReJOWW0+TpTLEy1RAOh3a5sQKdExX0MBESC5f+w57tCU/HGto3QRCFZfh/C2HSJez748hTyq6rN7vXJI" +
            "vLmFTkoYmdmZ5mICAUDyP1ZWSMsHmXWYUgIESEQQSCYsUWY8EcgsoIQFsRIa1WOMPnGHteGgooQhUtO1HBhxwqhk0ucDxcpE/pNr" +
            "Roz5nTlD2S2T7nuu35b13qsmSJPY6cRqHhHBSDq4CBklEK7FFUI1v88SybODpUgia1DSelmMEvFxpjCDg1DynxKuH8xEn6NENu+d" +
            "LloMBC3H2KVENciou9K/dwbWGSJkbPu0oqGVEnvyXMRIKSWIiP5VyqCmuyl7XC11kRsqa2sxq9qpT7zeYwgSCEy0YIQElF5qRyTz" +
            "XIehf3NTikQKVL132tf8XpUIUZK1swbLyRHVrD1K+2aQNDPwkskmSKH/MMYDgJFsirSD58TlmUXN9ziz8ne7UWOimI9QOiKpZK/J" +
            "6xPR5f7OtUOk1OWfk4OfWeTrjSstvoAW2Ck8vq5lvARufld5DhXdldalLqM7HgtEjUlqAip+Mp5wPZzzOkNV5YtizSz/pHq2NG1g" +
            "VXl6dbY6g3QDaAGg245oYZtQv7Na8JlkeX9/J5PNi8VzbdkkceQVjAJhMPogeqGKYj0GbLukNdgxENnWvU82tZIzT3RTp1TumUEQ" +
            "xvwgFUbI1hNfRMmCMsVBxjCXADJJOpbWA6TL1HmpcoFLEXcI4O3WQxczwOpzn8O2C/fsV2QGkjLxXWyKABj04aCWWEXH0ijJkoci" +
            "zlEdRYmQqG9Ce4camEIZdAr/LZ0FF6dDJNKDpkPK7lpxQTrZ9YNo6lhvVs6l5nTPjF+UCbQid62Osc3leGz4HMx+FIbMQPuwMhOK" +
            "iiP9/iC0LNTcA5azr/yYPtuy90mpfZLrslLtc5lGCDCoPmdWBJ6W+COlPAkGEFjETXRS64QBJFbHYiIF3OQ4yE1cwBkKUCtMk0u5" +
            "UG/2I0k1S4WWWIZRDCVjFCYBSNzVkH+m6rmehVfnaFwKgYY2LWjq4CRP7vOJElev8VJKAOg7+C5yHLqAz2War9grj3mjdNqDOd19" +
            "1DPj91kcLkEkAOTouwBqbEABlAdzzKyxCGD3iXGSrE0jluqBY5cwTb2iojBahLG9LcN8zpIUi+UyUuKyEqVnau81wx9EVEr/sbFb" +
            "XtvTeyp0sauOqOamc51JLEHt2r9MW6gUtx8cU2EKQTD5LlnfRbS0aYGBQr4yex8MTF8W6zgNh4zdA6rAJMBonvYoIVxkV2IFCog7" +
            "szgSEL+z5AFX3VI1xgDSAbgoSrWEvins9JHjTQiCP8OvNeDwAYH2IfiKkFV+VX/DUEBpz761rDjpFrQ00ibmMrXalUiNetubaKnC" +
            "gEZ67+s3WtarpUGtNkEiQqq8rvUszNdyniSNF/qi+sP31AMlHVpJSHFPwVNr+at8v4mJ1FLt3tvz3NCsqX0uUqKERJdX4LqiBRLC" +
            "yAFcQXT26oInRY6WDFKZxc1rB42iwFkxjaurIYF9rSOoHimMJcgAWQJwb1cNhHwNX0EwAWS2mT4MLxAFJzfSBkDSeIDiqKTiACwV" +
            "Lp5rOauHpQ5hvv3geymOKzUjqJioa3439JUh0nJins61+GyVuEhBd1JK2g+iP1t+t7WwhUps6pPO54VlXyJflYLaXDWQHrDlbXm9" +
            "Ui6LO6LqWVVvDyiZuKPyer+NDhGBKCzJ9XJhIMO7RPBMxvSHeKBFnYYS8mZpRHs90USEQRvjroFe+XsAKtAwIddQrK4vS1nzkPe6" +
            "nhYuT1oQ0JMkXbqb3y0m6qUW44mB1E6jmLnLWG62txIt0qtMkcIyhd9r6WNbGimFdFfjCRq/E/wnfSf2YSmqvy7Q1DraNbmYuoPl" +
            "srk8Y8wbG9kmIQXiDfPFtK/TD6JpX54+WYtyFhNGrdzL+IFaoO90deprLy7UWqdPhASj6X8zrzNR+dM6uXIsSp1HFHO4T4ioDgbT" +
            "66IPpVKEflpsES2ciu58FEJSrASSitbc29lO95V+KyNImFJW/d0YLtK0gEQdFkpMOSox5jsIBDUwYU0KSqjbGYcgLEjJ1JpOdu4M" +
            "SlNOrM/vaf4ZUhy8K9hAUgfDCzASbJ0prjeFb+0MR+Hsvvhv8ktZikhQ7JsEPa+GMbPFms3VvXyNu3rQepuq0EuLHOhlX/iTVgay" +
            "pMW8vVDi9CTAIRKhqcUz+bMqqtvBbvFrF8vE6wqGJy07xvgtaOz0z4ADA8qi17gTV9VtgD1nlpnp/hzauodSlJX4ZPWiGCDOvAsp" +
            "0afHJV5TVpwEFl3Ie9TfkhGXcn9hzXWfa2i8oE8BaGhwkTLF30N+rSabDjIEzJoyie0+o5U52rPWRtFRociaErqH4uwvzCQqUggF" +
            "IC9CCHSEkq7QC+ChrBc1z5ioV95qh3Qa7fdsAiAE9qNmmKJeG98IVUpzWbhfOgThPEBqV8bXcM8B1ljrkwMUn7K4lKtUegML2rJG" +
            "m40xOrBHn5vkgYna+20lvoIQZ79I9iUN6w6sRTiH1J9RajhN6PNWxDmZqIwh2t0kYe6EXzFdPDgPugh7GedlLxyjrnB/6nreUUOP" +
            "9cprHgCAMcEQMnsBKaiPzJjSZRiZM7hqrRavT8Gzg03JXD+kpYAVNOAWJQQ7x1JTZbpz4ub5joxVpyMJMNhzpFuURKMmCSAKbKMS" +
            "WRQTGu0DDy5FZUXPzQcwRw83XUpwxQD/8JzteNEfTl3aY0Iv/EcULGGuWxjCtZC8q+ccE13CTvO0Fg6oal9brPAD8xTwph+BUV2q" +
            "9AYBy5lhksVmOVFncDr2k499AFbRekpuTIiXAakxhT3egtZDJMCibQ/wjNVDzbW2fy+su2O1WYrWcvUMgjYCMNoF9/fEQekQ7bjN" +
            "fqueyrhIKsKihVP8NuJOoWTESKZ43yAsZnJQaaaC2yTUNiLjFMNt/RkQpBGVdTdjGEahOxZuGHFBQ785DU0HZKqfqJ4r26z8wkVw" +
            "sVNa/XsVSId7CQNGM+Uiwxy0Gt2Z2otLhn0ayRKdhvHavIJlOnzgInXNVA8563pAJdqxJ/FC9mgskhkbhapFTXuK2psuC70X+aX5" +
            "DPn20RCDzA6uNyIFoRyROKvXudcDMZQ3qv5I3BqhiWix3tKGp/ogyv7lhUVjDMOYybjyXKtmPMArMLfPaM1n/qcyScLMprrdVbqI" +
            "gN/EtGpEHPJwmKA2xo55qNxvl44AxmgDFsW9qRQEDo04pd0tEXFIvlBc7o4VbMDMpDfGDC2k1ZFZJvNpZ94pO15jsijFmJaOyOVq" +
            "fHQyloEphkS1Aymk1jPdxdod3fDZLBV5FRFch3SIdHFwzFEtovqyIFsAIi4YiJTrHgTTraXF2k3gavfzNIkiI5bHuvmAEmDWY5bF" +
            "ni86iDcXKrOd3XGjZfVchzkWVzqNudCRuJJiANmqujIGoA5O1L6O0sXn8AGMkCMSETpDSqxPTaiJf6vw8G02a2EIhHUm6gant2Wi" +
            "bNdrP2MlVVHS99UcICR8hEzS9fIkaVwL1JEAspQJi7ZZzM3KxsEi3dvJucyfBUM28e17RTPKWlpvUbXkg9btrIJElM1430azB0sA" +
            "hYMPWjTsJAI8VMR9MHLgvqheWfpp9C8JRsVVh1omXYeg3buElO7iyk767KS+LCRLtR/NvnBnJV+vB7SyqvJcQql/KAcgSl7KqALd" +
            "1T6WMNugIFvdcupALJigCq1QkVZtnBPJaoYTNjJgHiYwCJABIxgiXLBJR9QSaqwkACTN1f19fouYbGu10T2bVyzgL48Pl7ocvyQZ" +
            "fVnIC9BRl4HmWFzy0D44LhwkVZiDUPqg0F/OURILaCICTaNWvsvSPKB8AmXrUVVHpXZD+yJYtvXAJVQk11AlEjVhtFLISlEqawdj" +
            "rpnQDEjsPNuxCgPlZQaShnHMA2NKs4JW88ckCHQvvAPsmnqpe7KrmlaZJ9wQqlWm01jpEGB2ed0pFEFSx7I70iZiSvtkqBYL+SXG" +
            "y7QiwMtUQgXKuEcgJsh4lk8PEUKS9UVU64uquHBvIZ3jfeNoCfhQB2W5Gs9i50J5EFjOWnBPVB/WcV4olX4o9Spmofxt5C1IEgQM" +
            "orMcJaiSwfdxxYpSaZNdmihIkrbxKDRUfSLANJTvTucFEs+fL81zf2ic0dwhQpoHOfyOZZXMzfMhys76Mwuae3lgeUSiLVh2IOGK" +
            "h4sGqUF02zTi8AA6Eihyvz2jk2O0B9xfk3/kBUdFS5IEkmqQZrMw6k9Ad7eWTVnqgCNIYqR5i5E3GHAXZwycDcA4PAnCcZZCGJQh" +
            "qahB06pBRwkBO1ruL5PI7h0pBQK44So2GuO1RMteBnRtr7nRSLTmCdTTXmlDM0CGTboSL5/bk1BzPglB5D5meQkk9zEkICVbr2Ov" +
            "1mW9MUeHSanDWBUjWhN0wtj6GknndA5XU6aLjXMZoGSyJBBSqbvwLBWllxKDMYASYzffxVl6CkcPfwWuPPxvYnvlHaDxOjKHDBor" +
            "1Lay+HkqSb9QG0XdrqYWA1Rqus3Ulr2n3NWnFmCi831fudb2scorYAif4mz3cbx292fxyus/jd35szgaKKs2DUHxiFOLfe6AzB7f" +
            "LqSUrHze/9lBQKL7yKGiMn+XVGMScZbOIabVHkIqywpCWQqJJCQ+ggxnQBpxzudIV74EN97032O8+nvXIMZvpUunGWfzB/CZ578b" +
            "r936UZwkwTzO2IEwdI5lcVVoQ96qcClA2XktFFNUrm3rcYmxwo2thOnlQTNH1d9BtAPJBqfzGdLNP4hH3vq9kOHzcI67GGTEiA1A" +
            "axLgkBnaUnFo/n3se2h9h6R90u0yU6ilifOfJLAkHKV34Zk3fC9eSG/BC7e/GccCbDllgB1L0UFyWbDW1OZ63AQaBZgecScxrFDx" +
            "jrWRkDib9ezWQx0fFFV4EjtUk4Eh/z5PE/jot+Pxz/87wPAURE6xxRUQJkVwrSZdCNCVVq6lz1a2/WbKxgctu31Ow1zpHIlmZaRz" +
            "PPHUN+IMH8BrL78PV5Jgp2cJtkDdmMeXa6LVpdCt3qiYOS/GBREIKWLKlkTmcPAiwlrJChAzYoprhQBiTNNV3HjDnwcfPwWRHZJs" +
            "QXSmwV2Hn/P5W6lJRAA2AIaMGYgxy4A3PPqtGId/Bcyzgu3wCGrmQfgex3Dx1+bRv1FAIEk24q6vzBgCq3MpLIJmVRc9oAX4eh4i" +
            "YN6AcY7h2r+O45v/PibsMGLUp49XVeYyTWC1QginIDlSf07NybLuRAmpFul+Xk6L0hdhCIvptah/vw87XtsvYe0Id0JCrQ56ZSev" +
            "N8l1zMIYNm/B9RtfgTuv/Ao2LGVoY/O0iAxpi3QpFGnuqLZsEZDzCBIEI6tS9IVA48qASzx+uDWN2+ZQYSAmPdp3B4zX3glKNzDK" +
            "uQfVE/wEvYsTDyDMeVB5C8GUO7fpWaJ5+WxldXVGgsLlAuDcf2Md3e7oEA1MM6Mmf2/rjx0Wh6/FQfG6/hEjSxagPq8tPtemPM0Y" +
            "CdduvguvvXyEJGd5qFd2qnq9Uv9snVrFb6b0MgAijCJ5Jrlesx7S0DsLO/Vmr4gM64bKL0TnYAAnR29HDBO9bJLEbsbOAyAYMKAe" +
            "UKfvkmmfURBvUvvZwYCXquCixIDQnCe2jAeWQ86zx5tnMKSbELxwIRl2ToWHVOvvtg8MmhDDvewKQCSs/pLJKxBTiDXIHqAcCkqV" +
            "41EkcyQR4IdnCOVV9ATI8AiyJ/uSeEedkNPpx/Hq8z+GbfoMNvwQdukcnHbwI+HMb7AoPyBGU8+YqhxMy2B4kSG3lgirkQc0IU48" +
            "gMDYVNWCZs1nfUoQU6GV+geQjW5AjnDGZ7h54w/g+tV/TyfljMPkdZ75merHQbLt5jDQ7MaPkcQlTwu6kygGhoA0aJ+Z6sMVrENc" +
            "2ot4dL4QQINgbbWlkmAwdiNwmiGkg3bBhsJloTnzuH0KV64+jVc//rcx7p4HbYG5Q4QEb3VFVJUpXBe43wrwMfbwkSjZOJZNcWdC" +
            "yTP5+s06DbJ0y3hTmQGeRtx88utw9fiLAWEQ7QBjzIMTA7IFQKo9AlFBLRtpYeEgf5qyCB0Qz3MSPyycMCZdCWZFOokISSO0LFBe" +
            "SBc7GZCkM1OXbcV6PUFd7qT4RiBM4BkYlemYGMMCaM4AD0CaAmCs9b2kY1x57GuxufYuvPTc12Pz+i/geLyC83QOYMyDSTsNRY0j" +
            "Jg1wyVuEYsqTRaonOQJo/bIMYSGU9ZVcuG+yC48X2GVfRkg610fGPEkxQuZz7NIb8ORb/zKuP/Q1QWJusnR1vZLXEAWCzuk8KuFG" +
            "IJ0WiznQrusIRXMgL2NZXnJGafrJMZGpmSyNxmodhOpZFfuKRJlHlaxhHaJ8ZFNWgRl+ltPR673q3SQJknbZziJGku3igWxF3Mfm" +
            "6HfjqWf+IV769H+O127/I1yVI4x0jomPMdMxKN1HnP6C8FPQfsm/SKqdqgAgi6CvzgYh88jV3bQAYm13ctqBOGk7ZyDNuM/nGE7e" +
            "iTe84TtxfPJlYF3QXgBn2oGx0T6esVTZsUY9cKIlInRKb3mixXqxba01J8xIOV5EOjZNqTixgOxPBJgZmEVjg03qKNMEHGVvftmX" +
            "si4VDHIEzNnCalPeinMMxhlw/CQef/OP4uoT34T7MkEmQGgHHu/XzCKl++NfUnE8gDAgh0DYtdU/rFxr/qp2aft7zw28QQKDhgmn" +
            "M+Pkyu/Dm57533B05cvAco5ksTGesvQRPgYYGGRE4iNkPGcvi9C+crUjjnTd52PfWf9E9E9/QyWQ+mpsuzPC83mnaX5ukLykVd4z" +
            "pwwh1VNVr9hWVf0Loi90XL5wCNjJ+c5e/QBef+H7kOgMLAkt0M3ojZGw0Zl/HQ9/3rfhxpu+G68ePYSd7LCZNw70bEC7zi8bGu1g" +
            "Crhv7e8BjUegVxYnUBJwOse98+u4fvO9eOMzP4RxfCNYJlDqnY6lLSJGSgNOX/sZvPrKTyED647rIqZW+kjTLiljX/4K47vgaMrI" +
            "uMiESHNDJACloOJS+EwAwFRxd3w+isJGEFctEgBEH8Gt574Odz/xNzDQbQhGjdNlAJPSMQCSQMQAZrAA1x79s3j8zT8J3v42zLtd" +
            "xmYaJTiwrMD9uh/yPKHqL0pUb7tQ87eUSjER4Co91rXlEYJznPF1PPGGb8OTn/9NYHoSwjMGJBCOIL7L8gz59J4JDAZRwt07/wAf" +
            "/ejX4Oz85wFQwaCxYZqS5C3dg9I7NJPJJVLEm0Dx+VCqljVsU6YLGwYSq0aNTJQzmDmSKkFUmEVNXBdtyMBazRrR+9WzKwOa5AQ3" +
            "QLj/6b+Mlz7yjeDpEwAxWM7yE75GAmRQOSARYcKM42tfiiff/sOgm1+C82kGyQaEAVPSffCFpHr9zv9axiAQS1bbUnK3TNaeALtY" +
            "AiCAZAuhAUgMkg0SEub5HExvx9Nv+vu4+dh/gVk2SCSgQcEyzFlyD2DKb4bUiXP7+b+B55/7Wmz4kxjwkFJWzPsYQisANnNmmiTZ" +
            "MEpCGCS3LXEG/TQbYyjlVM4iMO8zCWVfB6NuN9Ln7pD2qAbdlC9q+ILEICZc2Z5juv0juPWhPwm+/4tIdIJZsAC5uZMIIxiYZtDm" +
            "X8OjX/D3cPzon8GpnAPYATjRxjez7oBUAclLqK+6LgJhhw0Lxt0VDADOeMLuxpfg6bf+JK5c/wOYeQJwFGq0xs1g2uKMEiRtkOZX" +
            "8NJz/w1e/syfxwlex5EkpPT6QTSJYpmuMdNVX3kCgcVxnKm0VnqJcPZMr53yWc40Lu/MkqCfyisSM5eUxVYpWMla0W2dVTQDvMGw" +
            "G3BdBhzd+Xm8+Owfx+mtf4oRow58XQaZSBlnzGCcpWdw483fg6tv/A7c54dxNN/HtgNie7io23YYoDyM8Ygo1GGdLhjmDZB2eF3O" +
            "cHzzP8Sb3vw+DMfvxoQdKAEDnXf6ZQDkFBsaIWcfwqc+9lW4f+u7cV0I4zSCmGHv/FglzcY16CSTnBYJ4tJScQ7m/BfV2wD48qEb" +
            "WspgyUC0nwJq9CtTMDOYe+9l3tORVkmkfY2BssSEQDClGTOnvOA6HOHG/V/Da7/+R3Dnhf+pWHYVYJwzVsKIkQTbWYCZcP3x9+Kh" +
            "L/gB3B3ejInnrMcDXftwi5PVqqQ9zRcRsP6VZlnU5hGYTnE6Jzz8+LfgiWe+B0jPgOU8i3+PkalKxJTuI9E17F79v/DpZ78C8trP" +
            "4SiNYEmYx3NwAoRP1onqtUWQ3/ml23ji38Jw0DEjEYhi+kEFxMBqqBhO8h9iCEWxj+lMVqchJ8c2dpQHKUCzPKK4KbFds5Vg0q5p" +
            "RbUyEI0YZoCHHQjARGegtMEx38fpc38Bdz729cB8G+ABs5wCPCkGg9NF6RxEA1jOcXLzD+OhL/xJTCf/Bs7mKU9oDPBlhGAKODNx" +
            "+Yx4qXRqEeW1WZ5RSD6mRvK5RbTBRk4gOMX99Pl47E1/G4889S2Y5CqACQNtMRAD2ELyxiYIBCwThAkjtnj9pR/B8x/7o9jsPogj" +
            "2ugL32ZgTmpynzl9C6ZBkZ5uFIm9TLfgHRHKDGIYaQYG/RvnhDQTkiQkzlEBIik/g9xBxIRkqkAswA02g4qoAxsKTxk2+WJbAZNt" +
            "EwyI53sXmfSEgbMXmoTATDinHQQJV9IE/tTfxCvP/ins5FmAjiEyI/diMHtpAyQgYQueGdvjd+PRd/wY0sNfDdxjbHjClLZwp0dY" +
            "4XZpEz5jqlQg6r/MhtlyG3iD7TxglAn353uYN+/GU2/5IVx9+D8Gy4QRAhJz/m1ye5MgyTkYEwQDkF7By5/4Lrz48b+ALb2AAWM2" +
            "78GNSj3ETVJrhCJdKG80NDRiKs0nEmXLjdVXhiI0hNVKFQLNOeAkzy4U3bdIptf1O0xsr7wG8bNNSURdPwyege24Ab3603j1V78M" +
            "eO3ngeEIjIRZBsw2xcJiFVHebMfDM3jszT+IzRv/Il7HiO18nmcSIhMtU6vqtFBUMUKhr0y+DsIYhHE2zRiufyWefNtP4Ojql2Lm" +
            "GQkneVpRXaeo6zRhg3T+El5+9utw76X/FleHF7GZRggnSNJpbfX1APFqX5opX9SQ9++cnYHCWUJEdYaKuQSJOVunuj7qEtucRG6e" +
            "hSjE2KFll6Pt8cr3mLkC0xZHZMx1kD8R4hZbgezaARCcpR2OsMHDL34Kr37wT+DerR9AolPQrNKTwrESJPpGoQEb3mFHJzj6vG/H" +
            "9bd8H3b8FGSXQLIp7oFoCCgtXQekem8dJKtX3kIhiAcIM17FiOPHvwFPveWHMIzvwIxJrfN7OiI15mEhgI4w3/95vPCR3w++/eO4" +
            "LoRhlyBMEJp8V0xrCOg4r/QoMlOEwXYP9FzaKLNU5QIIXur8WRtEpdKkeGoBGusOhc5wVtd2Liy+dcauF+CdZwwUhB0OwbUB4Q8A" +
            "tjPAwrh7bcYgv4HzX/0G3PnUdyANd/LirOxgW0Z8ozYJhEaM2GFgwdWHvwY3vujHgKMvxm43Y8A2u68M75AxEoVZKIs/HzzKlBIY" +
            "SQjCO5zhcTz61PfgkTd+B+Z0kp2DaqmIHGF2tyIDkifeQMB0+yfwwof+NOju/4N5M+IMiqeGHYQYicshybFf9vVfO64eQGnjZyoL" +
            "tcpuVXTb7tqUF6SIA7LDSUUdgpmOAqA84MeANgYkGkCSMAgVCU36W4DBzMjVJgcVylgA1TzQDJEcA7QZX8fZx/8qbn3kv4bwcwCd" +
            "YMacVWv+lt2jBBA2eWFSZmyv/ju4+cXvQ7r55ZjOzjHMIyigGFBua7ZSpagti0agbPtlplO1Qsc45xnz8IV45G3fi2tP/hkIHyMR" +
            "g5LGKoNAZFsDBTMmMCcQZrz2/Hfi9of/HIbdxzCMA8Z51gNBpVg9wll1hHWrrva18GN9fjPZQA+ARge6Ka99HZ2DEHjbRRjCnNUc" +
            "Z2mTVaCAZgYxQ1JCiurHFs/M9D5UzwY+0M+lGrzouYtmFkFcfYgk3JQt0it/Fy9/8E9juv8rQMpW1iDAKGX/vT0NGjDLhN3mnXj0" +
            "bX8Xmyfeg3k34+puwslOwPMIlg0GTLD1sTL7ltbXhhOOpoTpbAKu/V48+kU/iuPrfxjzBEjScFSr2+MnB0AmCLbgdBu3n3sP7n/0" +
            "L2IY7iKNBMGsbWwcoIbtrJ8u0bXeC1wWvZdme5AwKqnMqCr8gOJPsv9lGYUOQIEjo/gC3FloaqowSHvIkRGSODNkUJn7G+pYrL7u" +
            "a7OxM8C4N0zYYoPtnX+GVz/wx8C3/1cQjeB5gxkDJlounAw0YCunQHoCN970t7B55jtxmx7DDgwaZwwyIEmWFAnBMRjr1rUnFsI9" +
            "2mH7xB/Ck2/5B5Cj34VzmYGRQRoPLEqrDQjzDjNtkU6fxWsf/CqcvfD9GLcM0A4kc9EC0vhpfPW8hhoXJYGotlTmCfitdq6ag9Es" +
            "b13WAeWX0oHceZidjsYf1Gcgt0J4OaBlYGspQ46PwpEngQH2JfdezwgMq6Ca6pX1pJ0MIkw0Y6QBR7sP4M4H/1Pc/9RfRxrvYSZk" +
            "q6FTb8JRtnzoFNef+i9x4+3vw53N74TsZmxlhx0RZsV8YSR8QIgGEDPu8TGOn/4ruPHM38e0uYbEZxiJMAiDRJUV7bQ3BYIdKA2Y" +
            "7/wcPv3hr8R852ewTSN2apwQExKrqlkZE5Mk5YSGi1MPz7Xrd8Kkf0BZONQdIUoXUZBcZIxo0yQOcvju1kcEWUHMZW+zvcaA1GOg" +
            "Ol+QIxsPtPQN7E8SGsO65UioWVcTHM0TkjCYsuPuhF7B/Y++F3d+/S9hO70KQsLsq/l5uWACgYlAGDDgCMKMk5v/Lp7+ou+HnHwJ" +
            "TnnGOAOQAUz5NHubrRDB0bSBTDNO05vw6Ft/ADfe8E2YKO/LGrBBkkG94wCEkWYAPGOmHVIC7r70Ptz60J/C9vz/g2wHMARbmV3q" +
            "ZNU5wywPw4S5g/Og+gJ1j38oXk7q3IWvhwlnRi04KEsdYiDNxf8z2IRWLMQSvKseoZE/UyGOClOEa3ljWsFIwvlEnySZWYQFM4u2" +
            "U5lIn/XAJLL2rcwaXarI2fPzpKEimKkiMahmlUiCQXYARmw3jNMX/jpe/Mh/Ap4+BKKUwSCG7GLA6zmQC8gzKo1g2WE8/lfxyDt+" +
            "CvTwn8RuYmxlxmbOMcW7gbDDVSQ+wansMF357Xj07T+B40e+GhDBBsjbsxPBt/UQQJQ3H800YmDGq5/4Ntz7yJ/FkfwGNiCM85yD" +
            "5bUNhMItBPP+xwaTet1txvWVmI1tjpRIanFZhLrJEFWOkg8LMzUdXQSDZJ9P9q5lCzwLZrNUyUu6MLXrQsZImLky6fK60IM5F0my" +
            "xTEEHstSid3/sm8NK7vjBpykI8idf4jbv/wfQe78MxCNOMcAphkDbxdNTrwB84R58zgeeesPYvPGb8X9+RjgMxzvjrGdTjDiFOfz" +
            "fcyP/FE89rZ/is3V363e8AaoI2Usw8AkCTyMoOmTePmjfxynn/h2XKEzfcltrUbQ/LXmsknADKTg+PTCPu38IYwXmN1BnKWdeMRh" +
            "W46ZaBXWBZCYi0e5dnnU25rdkYbAqYBbKFVQUsRHS3oWSWCOOTXbzaMYyovudpKWVuTAfJ4w8IQbPOL49Bfw8rNfjfsv/SSOBBqr" +
            "1NndMJyD0gSIYE6Em2/8Zlx969/Dq0efh/tyHzi9j/Ndwvbpb8ATb/1+4OhpzDShe5QsE5BOIXIfIyWMd38Bt371j0Fe+Mc4GUac" +
            "6plLuQ1F4pOuJZJKHJlj4yxPYAAsq29pcccuF+YQXXEXDUmOviCzug0vmcozyzwpYLYoRczZMx229USg06crXrZjz0RQNg2Yy/0w" +
            "93Pd+XYMHkvZUlR4v8ZoQdeXqnThljgHaaURV88/g9eefQ92n/8h3Hjjf4UJNzFgRgzCYmwBOcNGBJARO5qxffyP4Ikrb8PrL/7P" +
            "OMMdXLn5+3HloS+HyADCmW/PXnbOjElOMA4Jp7d/HLd+/Zuw3T2Ho+EE4AnHPGGCxYmXgwqsJAu/iBjH75ECXhVEl/GSeDkuyZru" +
            "57wbJ076BdpQp7AVZgbO2B1rZX7bA5ayUvUGgwAOh2wKSz5GltV01XOFWATbRi11qoLFqDBDfRUJMucQTkJmCg92RKCjdA1AepKa" +
            "EEBTXuGmAdfkFu5/7Fvx0ukn8dCb/yowPgbmU1DaKCDNYaT52C3CiAGCGZurvwMPX/0dsf8cW+Q0Iy/zZ+yTadxghOD1578Ld3/9" +
            "r+Cq3AKNI0Qs4F/BK+BnDSCMp49faZKrawEgM1Bcv8tE4QsJkGbOsIxijE9ELiblkuMbpbLUa0RxabkFqKUZCHtmI/ioKZLItfEU" +
            "UCk/Xa9aEVRm08VORXIrLKndv4xKNgmzJNd/sgL1nB1MM5g3uDpMOP3kj+H+qy/h5J1/Ceno3ZiZMaZzkIbIWqfmwRnh5qMxjuMd" +
            "6/wcLcCqUwdsMMyfwK3nvgv3X/hbuDZMSDyAp6zuynvbQ6uavqmkjTRMYr8l/F2UWklm0s1tWZ2Mpu5Q57XXdUXaquIZGEV0cJwx" +
            "AhNEkRZana0E2OZE15txbcy2OZskW0u59tLSfIStVIdCAvAtfOEhI7Jcs5mrdByLYCLglDbYHO2Ae/8It37pl/HQW74Pm0f/bZzh" +
            "CIl4Zd9nKuV2kvAR5nSOmQlb2mA+/xW8/OH3gl79aTwqhN2QMJEUEW994w5YFKZYFF6ArY1LUqYy6XKgG0gZRLussm+kc8B4GG9G" +
            "VYeBbSVBPQ2C5LFAewa5Jchyx3WZ1ktKIf8l1bV7u22l39bJWgugwmQCmK3Pc650ZoJgAgljJwNkHHH13kdw50P/Ae595n/EgHOI" +
            "DDjYWRXrS2cgIWzTBtPtn8WtX/5KpNs/jSvDAJYT0O46RrH1q/hXVNMyMrATVhMWsO1zIZ3WqcyaWd0AZcxEN0EYgK6lm9OIOgIg" +
            "3rOkO1PJC7GfVZL6u6jjwEGdzoqKUagQemHSwS96txIx2bFoZdoJrgoeagxHpTwm7GgAyYQtTyAeMBOBN8c4me/i3rPfjOnex3Hj" +
            "Ld8K4NEMMEhQ1q2soNbaEkB3hQ404N5L34/XPvpe3Lz/CjCOOGdgGs4x4gxpTuCVfVuVUI90xxoDLJAweKurA6GsbNlaWaV8B+pW" +
            "d5Q0Vn9PwlWMYasNhNEDxeYiU21nb++NdiZSZRb1dheCoTrTdbiFna44vUrKJuygk63iCsmIyHlKxbq/xteVdHmPu9E9qKNuBmXE" +
            "hwGYczTjMQnOPv6DuHXvM3jo7f8DcPQ2THKKjaSgly3ttJ4NZrmHhKugdIpbz/13mD723bieTjGNI0TKQqwL9TWHX9TPnkdxWLhV" +
            "XpclsEVWX3JoyyQNtidoGAg5LTIHEwp1/I9oWSkwU9Q0maZK3mcfEh342u+15P6F0N/2PcqQQxOv4oJGvDmWjYwWQJPlTaUXMhab" +
            "AZohrFB5C/CL/wteOf0Qrn3x38Fw9fdgAufFCFvNJ1EwN+OcdkjpKmT6JF768Ddj9+KP4uYowHQVc7rnYSu1BGub0mEokzIRg0Rp" +
            "QKU5ZZX8ot5VTKtWWGX4oECBlSfDxOxc8+qlCecwdet/y7AMMXNJG2MrYBU+MXXIGlB2QWPr+gsBPcxjgL1kK2jINwYa3pgzrRa6" +
            "SRrvZM+MfIrt0YDxtV/G6fu/Gnj+JwBKmDFDZAeRHPjFEJxixEgj6PX345X/908gvfgjeBgjhnmEjHeVzqTrd+ubD61P8kY9Qtzd" +
            "63S3mDK0P1Fx/O1PtqdLw1lRliygE9870bb1cMBqnfG0vofo6j73j3co4mvNAlFimIpONf9EKvx14ELJMjlI3ENIOYHNdhtg2alm" +
            "sQBupiZA3/gsGJnALNimLdLuE7j9q1+DK/c+hOM3vweUHvNiEoAtnWH34j/Gax/5FhydfhjDcIxdOgVoAOYTEN2vJl7VmDibbT9X" +
            "sC7Cfpjqs2ovF6tp1XpbJKmMmGz5NSBdr+kQFqkUrUW7HvfIK51jEWNF7KpDuYyHSRSCv1raO0CVvYg4HgKgp3dkCy/twUBeha4K" +
            "gyk7BJtcDtiBMtuVbIL5WcpTlLJkNMaJ/UW6b54lv6OZacZuIBzhFOe/9u24d+df4MoTX4rN1XcCuAI++wR2L/wT3H3x/8AVegFH" +
            "aYuJWb23DOK8L989ywE7RgvXZr/72J2BAo700agH0Kwls57atyzC+8T8VwTiQRucMmbRUGOL8szlCyifCq+aUyoVajRw9N76vJb8" +
            "wrk8g7WRAn/1kq3iR4eheWS9tKC2wUDyc4nD1iAJedekmor2JOTSpcLSFQeUDox63JdAiDxmhpoCJIUIA+1sUbBNRDjazLjywv+O" +
            "08/8nzjd3kBK94H5FIIRVzY50nHifHpI0qPM/PmWWAkD7Q1ItWWErLpiX1JnsETbpGO9F1+KdoYdAub720OxcRhS0GZidPfKdIKt" +
            "SXlXW6WCYuGkzGMb1HzNi3LweqtZfEXXGU4ubGybeGbvYFLpwiT1CWHGyQTnMoKpKR1UP/CvJrKI6PyU6P/+KQm77QBJgoRXcoQA" +
            "pVz/nIPiZyTFWsWyqU5SdMkSVGhFfBTvCAzn3AKEwVRORAmxwcWdahNevfMmhVvGsH5zSa1lm9YQFJM9cI4/PTpglbpQQPECirqw" +
            "ba4SBjRKrnh29GE6OoBixwGUV6Nz4QBRlsDWelNj5hEPFgzBZqi4yi0dXUus+FLgqN8EDJpHbCnXYcFVE006KISidOw58f6qWx9U" +
            "kg2IGLWBs1hcFeenbeNCcaKJllH8QK0ca6qGwgyGmvdKH3cGSPNBBVb0QlvQasR1LiDJXvdEywy2dlAdZwuTQAiv/tTOo8ijsbMO" +
            "TL6Y6jXVE9PUktLTvhvLHrNllPygniprai3QVoBtLa8JyHu5JIdyTiQQyrE/pEfdkHBjjRtRDUUmAhB5oZ54kDLrA+IPklSLIZMm" +
            "WiQf0LkCfxGg9WctgTUpwxiNKdwvjE5FhNkkFsLILunLCq1AYOd6J6KiPlxrUKWIichXy33ToQLovGaSD2hhksVhtdZvIwtGRgbT" +
            "aiWV0yUK4b5BNKEAPpRsbenWKgOl1XvRVh4cdW+SS1mvRnexE7oSe18snddneeLsanBNEvbRtEkpQuUc8wCiK7VkC9g6mRMTRgHY" +
            "jQwgcr4dTpWMMbUvDBlESzGFjvbL5AG8LZgpEoRi5XqPOEogo6aCJPnSIH6En475IpE1SrRcEXX0xbKb0TII0YjH2Mh+RUVNmCrp" +
            "5nf1FqSyYYrQ3kU6QCgkP5ZFfPTNvPZiwmuqHbuYehEcHJFoNNnujPLbknYKL0m3EFYXWB4LrZBBZ/5o+KYMRQUcFgNFOv26r54u" +
            "5eflBpvtF7Q1x//o7JHSeUUzBIgaJVJNeL5s7+ls1JJ/8T3ZjX5eNgG9nXGOoVba5EB+JVVqOTAJBXd+PLAij5NkI0eo7Mq4cHnI" +
            "fEeqIaIPyWkwZqjVumBpK5rlaiOe1VwKfqAwaFE/L5MWbKEAphPjPiy3kJoymoH1EoWAOZ8pDQFIzT6zbaTznP+MfEWAzCU0Jb4O" +
            "09fwKmHW93T6WT+B/hKH3QGvToMsJfay8JzXBoNC2ZV6q1WNcNI3BxgDXMxAUCiSoz1TRWtMJMvxltgHdo8DjtCbYz7VIsg3KraA" +
            "F2Kv69QRcLWDMCAFQZdOZ2gssmVZa3TusEEy2xiWyK4CKmIehfa6j8n3KsWBQRBmbuUZxxOCGV6nwZyl5lKPUi4wS5S2ds/xH8I+" +
            "eidcXBe6KnVVESRXVK9QiUSCWRhjiFpY9KEQYiAczbWgdk0ZxsNDcixTSCRt/iytyvyQHJFY3lMqgDBkJtj73v3JSpqUPfDlkrSQ" +
            "RI8QSb5KLi4Ym6YLF6uDGZRC+JjqWqoYwFpXGKJ4qal+rhFVZO9DoNbbXZL7QNR6E0Th0HlKLL6ZMtPZJjyJA5hjnPy8NMlH5Fgs" +
            "EEem6a20c34tqe3hqoL9qHwRKv6cGKrBNrls5R1BHZup7iGt2t+2jypIBivbnhzdXncdHBdQC8iC8RjljlrOXWmkhBT1cyG6TO4J" +
            "VR6uU8AuNS5pF3vJ68+vaChN8BlfmV/1c/bNLWQhjbosstOYq3V9VEtCYdZGhJDbWK6Q0hWlWSmrMHFork/kgzC0cT4VaSNRLDuB" +
            "Raq0UahOpTvi9KZO0JGjh86VV6orieIahi/0tw9sGXWXJqRnBwaR102U8Q8rOLTXJsTq8++y48NOxwiVViqSTO+52V47xEr5QcWa" +
            "4zLOBC/CZqc9o/E5DvDJcaFFFiyaGfW8lKNoFpgmcr7WTUaPh3ME+leSSyEK1IuVn+k06Sed8uKk9pV8GNMDkIRxweEdmlK8JILY" +
            "3ioWKmABADUT7E3hOZFqqACbkeKSDcDy7UfNBFm0I+5JUQxU5HHOyMLB4Vjjh5ojpM6jvRzBaE/O5Ur0euu4jQWGSE43GvMMyU7j" +
            "GZWXukouDzQkmLPUbc97ktxg5cfS7nqC5WAdKK6LyzV5wZ0wkkVx6ewWSrVoJipq0AsnHxBf3pAEc9/YDoYEQuIJJNkDFgPPqjRz" +
            "9kVIwjgLotmevxtuqPu5mrRYLq9ksWQS0q7YiIi3qboXqjF1aStmUYUYKBafTbF7Q/2rusZlWR1CQVCcVgZUsMGMhO10CqQNdmnG" +
            "Rg9wyCLGkFSkOR+OKbqUUXRS1Ou6bUsXWyOQp4rRs4qbVQ1aFwh5PJA1tBkkCpm7YhYovdp0BLLf1sMMURVdigHAKWFgQZqBHbbY" +
            "8oQyBY2JAlFWxWLqSvkK5P1pLccaUEwEWyyz132a6rXt2eS6k5bER3BpgmchFMR9LIuJI6VPKHhl83mFgdFFQMTYkG6IlGOczDuk" +
            "+ajQ2EmmLvf54AiUpa7UJr4J+jy/8vjlMwuadkh43ZObZwFLOMygAl3LhIsCPndwXAzxGWEnmwFdEeREzglHs+CMbBbFWajNDTyS" +
            "YVrACQQs3vvaerRL9wDxngsO0nJyHI15cEtrvN8WGC0/Tk154fticHqTEXAXv0l761sWnKcRG+g27M5bjWKK2MWOSCjQIDAnhx14" +
            "FY2Wu7gUpWUgCEZbNoiONkpt50aArGLbmdaGu37G1Fo2HVdCE3ViDze+APe3z+Dk9IPYbE/hSrURctWWaQn2mAnPDr+E7spNSdWv" +
            "bjIvgudYzLyV5hAWnUzNlxxSu1JxH2apr4aQZMI4n+EV2eDqY+9qa2iIASCMshNV4CvhYWIag8Y6s1QsktOMGnOSekBaEoyVF1LN" +
            "1daMj7NFpHSU33P9CR1Yyj3FOSpOKKiEKiUwA8O1t+Pq7/l63Hr/DwLTSziSMx8Jx7hGW+ggCv0nlM8vzNeoO4iC5YB6o/Jj+e19" +
            "RJWUiafPlokm4fGgsqkuXBpaRocjsY9NWrM229SGedUJEwETjTifj3HtHX8IV575crhqqfrUfrGeHCv5yD2xmJ8wBo3JvlSzpX3+" +
            "lmoRPSBH9FB0jjNdV+JbMBrwjvNle0Q/MSR6tJlBtEGaE0ROVQ0s37I3kGQ3+9v/Mzz0zB/EfPoKZNig4I5Cy6Lf26+yuNLQWKIQ" +
            "0UizC9MiVGP5TDHHyz2KYlSi5iz4iYJZ3RTm6XjmzIzjNWxOnoaIHd5Zm6O+4YknpF021ioHSyUhG4UUBEeJ2sxqLN9n/W3qbdQd" +
            "LNIU1vBNmYnKhRb8EyrNE6/MBsEAmrYA7kBeexmE/F7idhux0IQZI2YhjNunsd08Xb1F2YfDccY+5WN1158xHfyu+gdIS/laHWMA" +
            "QnHhdCBUw3rlN4UCBDN2PCMR9OXndX7gHIQj4N5dzHQrn0cU30Ycwzn8S8FEWX2VawVW5tjpHEUurtbH5YJi0E92Raq7+ZQI5esS" +
            "kdiMLGVn5MDA2Wd+EUd8DqZh0X3EI0YQhrDpaeDY7XX3QHrd3bnnPRGe37N88blIrcXjKwH2G1FhLZ4OOZZUsgKzJKyMsyyFqZwL" +
            "OT//LyGnrwHjsa5pRdW1eNBp8G8mVIJ6W+QS3Zm6mBJ2v4lup3Cb42o8oEsEpZAs7O5hxAle/+Q/B7/2Sxhv/k6448jrMvwkuqJv" +
            "1ldfs9fsUwinZrDQ5M/PGE7rFFgKtb7Jlzq/K4Afyms3MZsxENMoC7aPwEDvLRkoOdFj974g9/nIW2B4HWe/9lM4PhvANECif0Ha" +
            "pzTgvpWJ0UiB4aD4bLbexvz2FSBioUUcjO3SMF1CtPQdUPihDU4kwLjB9s6ncfsXfxyP/VvvxI43oCQYicFIuvjH+kRuCFUbtjvt" +
            "rn4v3Xd1M9vnhmayNMNM1jUFo1TlUGTeGn0Ondpaad5Ehlat2ScdPSzel88zqiRnqHPQJJDxGPc+8rPAb/zfSCcb2MEXXkEwRrqh" +
            "Jw6s0+L6Yt4RMJZFNL2TTRH9mrPzXHdWdnBHEIrsBQ6XEgiznGAeZlxPhPlf/jDuPvEOHP22rwXNEyAzaEggbNAGtQkNNaFYE+zl" +
            "3qGpWgYmqGhJTZ48n/enaoEHADJArwjtKCw5jN4eHoJfG3x5J/sFGKKnj0wvvh+7n/tG3Jx2OD3aYJS5Lqjm+XBPVxZEOhIp0O1W" +
            "KEMSMBK7o744Dl1e64eqJwdPQX6b+7s7+4UhtMFEIx5Kr+D1n/kWTGd3Mb77PTjFETYMECZwxdvaiLYwz0Jeb9MVWLJYj6ow/2Ut" +
            "T495rFNlNQ95mX1q9tMU70kZi242AuEcAIHlBKCU37nxqX+O03/y53DttWdxvh2xPR0hg9T9GZhDKvhCpY7epsXqvv4WAu3+2rVO" +
            "k5v5T2HbDVHNQOY3cQ4sJZDM2KUNZhqQCNjMd/E6XwF/4Vfh6ru/EvL078I23byUBPmtlJPJyGEHzK98AKcf/nFM7/9hXD//FE6v" +
            "HGOaH8KN3S1MyXxaBfjGSWiOwbpw6kyuJVjklEBTYKCyEtuIZuK99wmk77SKWp3AlDDyDkIbAAmJzjENAJ+eQTY3cPbkuzE8+S6k" +
            "o6sZ6JGVtrapnirQ7lhEDIOtTVm9R4L+e9br+oQ0tjaghaps7dxaSpADz3oa9dvSD3uV6qN3t5Ik56/j7M6zwPO/hKuvfgrDZgQP" +
            "x0hzxpWiIYWL5y6S9g6s+/SaT05AoPO/dk18FdYle9hHtaazL4qURz6AgjxUgGC2GdEGxBPm+bR+aZ2rTK+607ScguW5mkelbGNN" +
            "1M/02xbyXiLtU6aep8Wc4bsxn0ULRlrNRqmArAAYgLTZgtKJbkyY9VUQ+Q2IbRuStP3R3wTQhoDQooUAiDQeyEBwhdYvsG8awnpH" +
            "+yYwRKMNS9cAggkCQhquIG1oWbwzR29uWAN7LwOvaZHA/dKMUovjqjZEgyLkqu51kpayVyW3OyKWZZQFzhiFYOdnR0+WhVqACZg5" +
            "7yeD5pEB2W3RGAgLdVXauVieCf1UHV6hfZhSwqhiQsFRKIBKV8hiIFfgYcugEm21eLMMlLnH4/PcZKvW4vweo13zWlbFYU99PYfq" +
            "F/CKXlvOsyUq7NlGljM1OYJC07HubQvyeduEp0RXAXOjimAiKliDqp5SVYb133LMbAXCJnipntzfFa950lgqYTvmt5dJSocu/bcB" +
            "iyxicuouuChFC26BsfYJQMM9HSlVHKChrNYuiKy9iKQss64tPa2GWRJsoSSAykKT6Z9eyEC7qFnVoUzNy961U7xd8vWkGiPHRXX6" +
            "Mva3SDOWOvn7vvvMMwlJNxa6gg0iKjRsRd5Ujba5EmFnL/kGkDigEbQsnpVmZ4C1r15c7TY0XKJFB9ZAMl7rzjqTUqtzgjo326B/" +
            "Q4F9OotPrgdse484aNWyg4QLdPmmwraMCFmCICGgbArtESK5v2eZ8+vR8oMWrV0aVJ1g0W9BPbElDCPpdqHqEUEcats6lHdl1tKv" +
            "sGTfz5S30KDE93B10/O041UWiJcM1MYFtzVelHoSwGEAKoVW06VFJ7JDNmv9lneY7PcMG7OaynKZQLRnKaNm1mq67DGSfAQT+TkC" +
            "OoDNUR4u/l1flTYvTPl6Vggv0X2MI4KpH+P+vcizIwVVpDv9Udq0+iqknnrByrUyfQ5bhO33eT0JW3VdERUkflwFj7FJ5ZlIV9AG" +
            "pPdif7TM19Dco2nfZCpx5ZQ90YAoUM6ZkzNSzpdSCbP02ZqWLvoIWsyKqLKIxJ4BJBDT7XwxOhcNa5F3XNcx2qSz87QnkpfSrc3b" +
            "4+COCFkAjX4flN2zK4MkDaAFutipnaC258sPBEOWavnIG9su1cGMM9flETweqN0OVbWfYnRXpz98RnS2kCyuNTspqrw+s/bP48pb" +
            "Wg628eCpQFIhMTKXMf5crixG/mJNVOjeT23ngc7g9J6zOdRrBJaMsVqfPR4lh2l+/bCtSsa4fYmyJNq81H6vJ7GJNKje1AiSBq4H" +
            "KCwolqLs6VTzSfjzqKSD1VABRV8CsWtGLiPvQxr6DazqLeqKuzokwEmC75zYF5DY0djLUjsYaiGIlK5YUR3X3bYhXG7r7nj/6/MX" +
            "xYO9Yv2k0sRfW9kpctF+Lx9hvaw3YRJGcIi99R2pgXmwBirbVFTLPklT1L2dvtG9CwD1YZsNsF8r1/Oj0SiSfSm95xuB2zV527wV" +
            "HrRLnTXYWF20kmriWwYSHwIH4Y2pH4Ur66nxGSypOncJstw63WlCc6PQtI4ms5E0WgxOzbUmFhQTqZRqwVx1AMOea5GuaCG5TvYB" +
            "74HYQBNhsQjendEUP6QM0Armal/pkNKa3l8BlftEVriUQAtmjXnqY+/6at/zcMnj1qYyjNs+gTH3+8dzPe3mCa9Pml03EJ/co1sZ" +
            "XTFeiPVqRIFZ/lKt7dgzJC3f1pXHBnGom+qXOi2S7Z6ssgQs75crJtOZpOdG20SIZBW1piw3lzZ5KXucm75bpjNIEn0wtMJsbZP5" +
            "4gH3Ny9X13JhWRD1woL7NBo9pCa/ZEIrMv3wFu//nD8HlFUnThicIUXjxumFELYeCw4+90HIUoFR9By2AyDla2HaOpNt8GPwsmMv" +
            "ivsqRNskLWK+mTWt96KKlwlNAKBuCm/huj5oJU2z+bH6HqV7vCXtBSz5wug1cto2hYJpJb/o68bjEEQV6mxABFAGxiPN9YAs1AbU" +
            "fW/CiDPzCA3NDLWFPCw6c9Z3csZYIjbT0a9JWIKoZ481wiRfT231Z+xyls+ed89RdG2ZOolivUmoYiDbfLdmKi/LDpcW9VF1k0gP" +
            "V4AG/pq/17wrLEi2jdsGuQFkfkYTLw9SsMlQNkiIvjmyJHZLmHTyAaC0/209XkEAZyVWtpkC8WfjuAoxj+EQoxJTLREcNU+WT4Ef" +
            "RUNFz1+cajoTqWtfJL/ndQ9mqymxjqslSFbdWVLtOxqwlW51ao6fqwA6wY+80SuuRdyJSuVgTscSraQuYk6M1sXkW2Iwp7/CRyYo" +
            "Vl620iY7oTNLL3O3t7kMjC9nIMVGr816xQe9s3UM1BNK2S1uqemNcr65TwYIM01U+xEgIsVximZeSC2VXIpJniQ872kfbDLumSju" +
            "9siTJfalLXOYDiaEsxz1srelOx8o/A9UBkUk0bSxx8Un1A+W8rIVdhkT3QhFL85OVZMU5qpjbvolSsjg5nrLFBKeakHoXs1VwEsV" +
            "IxTyxblu+K+/lKkYr7KUYvV7cBAArILakLxoM06MOUvRBqOIlgxAwe/RtsDbXcEOavIgSKp6NaJFtibsOm/rKbVU5+zAZrZUdLTb" +
            "X+L7x20pwY+Ii8xhJmgFTJXURqJWY74QrRdNANKxNYzS3HWpp9igcRCKqoQF8KxoCHVdmNY53tpibpPUqldjHFUhbZyWLaJKKbIq" +
            "FyiqK1qzdj8uKi9CXHrOMSI7aLypcaWB7UyIlXe7JWAoI2p1H1JVm5a5dtxGTcDFyTqsI94rX4oWH01v97F0mNmLa/v2EJpW6LRP" +
            "AlC/n6t0fOavcoe5XssSqZlhWY2t3PcJ7WqlBZ9kdenvje/5PA4Ja+hlKY7Imqh+HfGafh5qmveoW8FEvcVdv2czboW58o+Wblnm" +
            "jy8y6Ui6Xt2LMhePrvR3YOoBYbHb8xUxblYuUE7Gi1isu0qxGNcaxpgDeiQMOouWATUHwaNOheIiMHZMA/CcW5ZlLAD6Urv2k+GC" +
            "dvDssXC9RBaaZdgxv3sr4EHKtKQkPU9QOgFci10OKGcq9pyUpZvWx6I9QKs/XrbK0I7FRc/tTybtRnuBfMthlu1Bktiij28kX5ZX" +
            "z6SQT5a11i720trwSMBYS2aJgNNcEjEK0bepNAMv7Y9GslQaS5CDsJqt/+VxWRLmbWprJC+8RBM2fSlLoNwbr32S5DKp7i/9FMII" +
            "fe2jcygi6FrXo/sSJWRxyrZlOT6/tA8WeKZptGn4eLM9DKQuPzOJHwhZSce0eK51Dq8yQJd+rcM4eHE70E12zvQFU168wGVe0eUG" +
            "qcFuv5Ag1S85hkVi2Z5AQkqpMkRIkA9XWD5amAmAi3iAyvF36/2ZeUKA3svKXFqz+VvWsUG/WeVtNyTLjpFAVKX54gxaVqi0NW0L" +
            "KU6zdWRYrKBKMuo9E7Y9fOjqF1FaIXRYoIVSDuUVKS9TsdP+dca0jFOVvWh/1QhUOlQvJkol1ihgNX9nql2I8Deieu+SGS7Cws0O" +
            "UcFb3AC23F+6GBiAX4ElmUncuujFO3dmVBs7XQWbuZu+R2yfcaTJYc2mTt5OaRWz2fPxrJ4Yc15bfj0iqL7fRBgksWUeNH1fPu3e" +
            "kvh2LAvrU2ecDT8Kkh3vQjUjNOWXsTLxGbf1WJ56QGMn1x2SxRNRgjDr814IYt/E0vxSo26WQCX8Iiwn1wETsCdcW+16WYVQPWcn" +
            "2rcHYB1Yer24TWWixSIaxjN/1r7yI/ZdXSd0a5X0nOjoa6CVGVpdq6VG/WUFHyyukKu52KDq2F4Y25CuNTWl9KRFq846c2KpvmKs" +
            "yxrmW5EOzezsrlK0eI6snRLaebFUr73jLRXrqrcqQ9oF5DxmSy+1LPoyFKK2gEBSwkh7tnz0kgvdNm+UJJZ3IYGoOrW0uxZT0Sph" +
            "VjVlU8FCVhp3R7BO3fe4LNREp5zGOUUc4rStbD8gwkpZxuzEAy/z/5K3BgYV1sMp6wdOXJRqEyT2o/Vvt9f2vb8TZRKMa6dHXDYt" +
            "TdEuXL1UIls5p84Ldhdx11io1YPq6FzjziaC5c6YZSWJBrN90Bpk9t1XxALTLtaZws/LW08Lqpqyo6boa43DEunWZunE2KykfUsS" +
            "Zd1Giis99cqU0JAV0oJnNi9PldNISziFlm1xzoRq7a1ual1m+eyHhXT74gDpRuqbKa83iFjFG6CfcEDeLt7GfVwFcJffbVv2xx9Z" +
            "XoS8YQwFB4e0tIlyPFBdQZ1hSWhmDsZyv5AxTil8saW2PY9wJS3Xy9wG8gp87cqdgOEghcWKaRnUuo7+DOwpkGW+HnNY2eo7QXOw" +
            "N1Bbho4H27LDb20La5ytL/5iGRDXk5zQl7J4IJ+/Fr2Y+haU391pYhStLMWMfqyfz+Swmm5aIhKqQV3SYAJ/ZUIF6MIgu2+C3Bx2" +
            "4hoi2YN9YmOagWg+c/b6PRMxsyOlMPOgE8IwYwu66z7r7IMTrcvFwwwiO5QgMEigNPmEjZWtqzAH9hgqfo9SNZ9hCbWOw7pehZe1" +
            "HKn7Izcl5ZDfFl8jjF17uoNkzTDGfdikDSsr1FVZzRh2BlSWUismezOx2KuWmjYW3qutgv7M6EiyA6RwtZ3IxHeYjRUp/YZXdBBS" +
            "1V9xN+w+csqc6OXqta1jaTUDlDDo5HDdCEGRXPVDpQ2JrD/WKfZ46VA5QT3RpbNyrUmaylwvlTyLk03DHnVTdXXSKW5M1usj64g2" +
            "9jmIg+4RJpdIeQ9cqspp35V1cDnIEju+4dC+r8JT78pLgtfusTBNWUQL90ax3hrNEEx66px+4s+b1vBTXEoxZPFA9d6wJteicrvX" +
            "DmQR15cqZ5GkCy9a7HMoGxm7l98UJgseeEB7qrpS26H+w+ndk6t978Tq45GWcGZjNQY1pts3J4sDsp70BAAzYRTYgmc9IzuUhUQd" +
            "TNmAVNSDUmb4Oqi0sqk8tGyQFtHdf0+BwVSC2bpSqwZXd7juu7cipS4qr6hrY37p9k2F6x20eSZPh7K6QfiKtD3WZF9qJmTnYW2x" +
            "mqYcZz1f3R1aImBJDp4ysN5/SmuvVTlv0pK1gwgAeLXDyz6ltNpLloe5MExkFF8OWeCaesB6FRj+W8QaQ4Wi1AH3McPaJDa64rMi" +
            "UgXEE6UMylGsK2pdIBT7p5kkzWfdV420wfoY+t6+rke/LochEAz4/wF0H3YOpDUp9wAAAABJRU5ErkJggg==";

    private static final java.lang.String TEMP_CHAT_TAG = "（临时会话）";
    private static volatile java.lang.Object sApplyListener;
    private static volatile com.tencent.qqlitepro.http.QqKernel.ApplyWaiter sBuddyReqWaiter;
    private static volatile com.tencent.qqlitepro.http.QqKernel.ApplyWaiter sBuddySettingWaiter;
    private static volatile java.lang.ClassLoader sCl;
    private static volatile com.tencent.qqlitepro.http.QqKernel.ApplyWaiter sGroupListWaiter;
    private static volatile com.tencent.qqlitepro.http.QqKernel.ApplyWaiter sGroupNotifyWaiter;
    private static volatile java.lang.reflect.Method sKernelGetMsgMethod;
    private static volatile java.lang.String[] sSelfCache;
    private static volatile long sSelfCacheAtMs;
    private static volatile java.lang.Object sTempChatDatasource;
    private static volatile boolean sTempChatRestoreDone;
    private static volatile java.lang.Object sTempChatTemplate;
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.util.Map<java.lang.String, java.lang.String>> sRoleUid = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.util.Map<java.lang.String, java.lang.String>> sRoleUin = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Long> sRoleAt = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinWaiter> sKernelListWaiters = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.Long, java.util.List<java.lang.Object>> sFetchCallbacks = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile boolean sGlobalBulletinInitDone = false;
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry> sBulletinCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Set<java.lang.Long> sBulletinFetching = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap());
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.Long, java.util.concurrent.CountDownLatch> sBulletinDone = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinWaiter> sWaiters = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinWaiter> sRichMediaWaiters = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.String> sRichMediaUrlCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Set<java.lang.String> sRichMediaPrefetching = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap());
    private static volatile boolean sRichMediaListenerReady = false;
    private static final android.util.LruCache<java.lang.String, android.graphics.Bitmap> sBulletinBitmapCache = new com.tencent.qqlitepro.http.QqKernel.AnonymousClass1(8388608);
    private static final java.util.concurrent.atomic.AtomicInteger sBulletinPrefetchRunning = new java.util.concurrent.atomic.AtomicInteger(0);
    private static volatile boolean sTempChatShowHookInstalled = false;
    private static final java.lang.String[] TEMP_CHAT_LISTENERS = {"com.tencent.qqnt.kernel.api.impl.MsgService$getListener$1", "com.tencent.qqnt.kernel.api.impl.MsgService$addDefaultListener$1", "com.tencent.qqnt.kernel.invorker.KMsgInvorkService$initListener$1", "com.tencent.qqnt.msg.MsgListenerAdapter", "com.tencent.qqnt.watch.startup.daily.AfterMsgListener", "com.tencent.qqnt.watch.chat.refresh.RefreshHelper", "com.tencent.qqnt.chats.main.vm.datasource.PlatformRecentContactsDataSource", "com.tencent.watch.aio_impl.kernel.adapter.WatchAIOFetchService$registerMsgListener$2", "com.tencent.watch.aio_impl.reserve1.unreadbubble.UnreadBubbleVM$registerMessageReceive$1", "com.tencent.watch.aio_impl.ext.AIOPicDownloader$downloadPic$2$1", "com.tencent.qqnt.aio.adapter.api.impl.AIOFileErrHandlerNtImpl$errHandler$1", "com.tencent.qqnt.kernel.api.impl.KickApiImpl$setupKickListen$listener$1", "com.tencent.mobileqq.unitedconfig_android.api.impl.UnitedConfigManagerImpl"};
    private static final java.util.Set<java.lang.String> sTempChatSeen = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet());
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.Integer, java.lang.Boolean> sTempChatTypeCache = new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile java.lang.Object sKernelMsgSvc = null;
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> sTempChatPending = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> sTempChatKnown = new java.util.concurrent.ConcurrentHashMap<>();
    public static java.lang.String sDebug = "";
    private static volatile boolean sBuddyListenerReady = false;
    private static volatile boolean sGroupNotifyListenerReady = false;
    /** 最近一次内核推送的群列表（onGroupListUpdate 并集累积） */
    private static volatile java.util.List sLastGroupList = null;
    /** 内核推送里命中官方群时的回调（由 MainHook 注册，用于免重启放行） */
    private static volatile java.lang.Runnable sOfficialGroupFoundCb = null;
    /** 只触发一次，避免重复注入 */
    private static final java.util.concurrent.atomic.AtomicBoolean sOfficialGroupSeen =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    /** 官方群「已确认」落盘位置与有效期 */
    private static final java.lang.String OFFICIAL_GROUP_PREF = "qqlitepro_gate";
    private static final java.lang.String OFFICIAL_GROUP_PREF_KEY = "official_group_confirmed_at";
    private static final long OFFICIAL_GROUP_CACHE_TTL_MS = 30L * 24L * 60L * 60L * 1000L;
    /** 已确认时间戳（0=未确认） */
    private static volatile long sCachedOfficialGroupAt = 0L;

    public static final class ApplyResult {
        public int code = -1;
        public java.lang.String msg = "";
        public boolean timeout = false;
    }

    public static final class BanResult {
        public int code = -1;
        public java.lang.String msg = "";
        public boolean timeout = false;
        public boolean muted = false;
        public long shutUpAllTimestamp = 0;
        public java.lang.String groupCode = "";
        public java.lang.String rawJson = "";
    }

    public static final class SendResult {
        public int code = -1;
        public java.lang.String msg = "";
        public boolean timeout = false;
    }

    public static boolean isGlobalBulletinListenerReady() {
        return sGlobalBulletinInitDone;
    }

    private static boolean isRealTempChatType(int i) {
        return i == 99 || i == 100;
    }

    private static long secondsToMs(long j) {
        return (j <= 0 || j >= 100000000000L) ? j : j * 1000;
    }

    public static void setClassLoader(java.lang.ClassLoader classLoader) {
        if (classLoader != null) {
            sCl = classLoader;
        }
    }

    private QqKernel() {
    }

    public static void init(java.lang.ClassLoader classLoader) {
        setClassLoader(classLoader);
        try {
            patchForwardSelectLimit(classLoader);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("转发选择上限 hook 失败: " + th);
        }
    }

    public static java.lang.String qzoneSkey() {
        return skeyTicket(null);
    }

    public static java.lang.String qzonePskey(java.lang.String str) {
        return skeyTicket(str);
    }

    public static java.lang.String qzonePt4Token(java.lang.String str) {
        return pt4Token(str);
    }

    public static int qzoneBkn(java.lang.String str) {
        return bkn(str);
    }

    public static java.lang.String qzoneHttpGet(java.lang.String str, java.lang.String str2) {
        return httpGet(str, str2);
    }

    public static java.lang.String qzoneHttpPost(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        return httpPost(str, str2, str3);
    }

    public static java.lang.String qzoneSelfUin() {
        return selfUin();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /** 对外暴露宿主 ClassLoader（供其它模块加载宿主类） */
    public static java.lang.ClassLoader classLoader() {
        return sCl;
    }

    public static java.lang.Class<?> cls(java.lang.String str) throws java.lang.ClassNotFoundException {
        if (sCl != null) {
            return java.lang.Class.forName(str, false, sCl);
        }
        return java.lang.Class.forName(str);
    }

    private static java.lang.Class<?> clsQuiet(java.lang.String str) {
        try {
            return cls(str);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object fieldValue(java.lang.Object obj, java.lang.String str) {
        if (obj == null) {
            return null;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
            try {
                java.lang.reflect.Field declaredField = superclass.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField.get(obj);
            } catch (java.lang.Throwable unused) {
            }
        }
        try {
            java.lang.reflect.Method method = obj.getClass().getMethod("get" + java.lang.Character.toUpperCase(str.charAt(0)) + str.substring(1), new java.lang.Class[0]);
            method.setAccessible(true);
            return method.invoke(obj, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused2) {
            return null;
        }
    }

    private static java.lang.reflect.Method findMethod(java.lang.Class<?> cls, java.lang.String str, java.lang.Class<?>... clsArr) {
        try {
            java.lang.reflect.Method method = cls.getMethod(str, clsArr);
            method.setAccessible(true);
            return method;
        } catch (java.lang.Throwable unused) {
            while (cls != null && cls != java.lang.Object.class) {
                try {
                    java.lang.reflect.Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
                    declaredMethod.setAccessible(true);
                    return declaredMethod;
                } catch (java.lang.Throwable unused2) {
                    cls = cls.getSuperclass();
                }
            }
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int colSize(java.lang.Object obj) {
        if (obj instanceof java.util.Collection) {
            return ((java.util.Collection) obj).size();
        }
        if (obj instanceof java.lang.Object[]) {
            return ((java.lang.Object[]) obj).length;
        }
        return -1;
    }

    private static android.content.Context appContext() {
        /*
         * 修复"临时会话长按设置无效 / 设置连带影响所有会话"的根因：
         * 旧实现只用 ActivityThread.currentApplication() 反射，在 Xposed 早期回调
         * 以及部分 ROM 上返回 null，于是所有 SharedPreferences 读写静默失败：
         *   - 写入无效 -> 设置了没反应
         *   - 读取返回空集合 -> 所有会话看起来"都没设置"，一改就"牵连全部"
         * 这里优先用已经可靠登记过的 Ctx，再退回反射。
         */
        try {
            android.content.Context cached = com.tencent.qqlitepro.util.Ctx.get();
            if (cached != null) {
                return cached;
            }
        } catch (java.lang.Throwable ignored) {
        }
        try {
            java.lang.reflect.Method method = java.lang.Class.forName("android.app.ActivityThread").getMethod("currentApplication", new java.lang.Class[0]);
            method.setAccessible(true);
            android.content.Context c = (android.content.Context) method.invoke(null, new java.lang.Object[0]);
            if (c != null) {
                try {
                    com.tencent.qqlitepro.util.Ctx.set(c);
                } catch (java.lang.Throwable ignored) {
                }
            }
            return c;
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static java.lang.Object qrouteApi(java.lang.String str) throws java.lang.Throwable {
        java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.mobileqq.qroute.QRoute"), "api", java.lang.Class.class);
        if (methodFindMethod == null) {
            throw new java.lang.NoSuchMethodException("QRoute.api(Class) not found");
        }
        methodFindMethod.setAccessible(true);
        return methodFindMethod.invoke(null, cls(str));
    }

    public static java.lang.Object createContact(int i, java.lang.String str) throws java.lang.Throwable {
        return cls("com.tencent.qqnt.kernel.nativeinterface.Contact").getConstructor(java.lang.Integer.TYPE, java.lang.String.class, java.lang.String.class).newInstance(java.lang.Integer.valueOf(i), str, "");
    }

    public static java.lang.Object createTextElement(java.lang.String str) throws java.lang.Throwable {
        java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
        java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createTextElement", java.lang.String.class);
        if (methodFindMethod == null) {
            methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.api.IMsgUtilApi"), "createTextElement", java.lang.String.class);
        }
        return methodFindMethod.invoke(objQrouteApi, str);
    }

    public static java.lang.Object createFaceElement(int i) throws java.lang.Throwable {
        java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
        return findMethod(objQrouteApi.getClass(), "createFaceElement", java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.String.class).invoke(objQrouteApi, java.lang.Integer.valueOf(i), 0, "");
    }

    public static java.lang.Object createAtElement(java.lang.String str, java.lang.String str2) {
        if (str != null && !str.isEmpty()) {
            try {
                java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
                java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createAtTextElement", java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE);
                if (methodFindMethod != null) {
                    if (str2 == null || str2.isEmpty()) {
                        str2 = str;
                    }
                    return methodFindMethod.invoke(objQrouteApi, "@" + str2 + " ", str, 2);
                }
                java.lang.reflect.Method methodFindMethod2 = findMethod(objQrouteApi.getClass(), "createAtElement", java.lang.String.class, java.lang.String.class);
                if (methodFindMethod2 != null) {
                    java.lang.Object[] objArr = new java.lang.Object[2];
                    objArr[0] = str;
                    if (str2 == null) {
                        str2 = "";
                    }
                    objArr[1] = str2;
                    return methodFindMethod2.invoke(objQrouteApi, objArr);
                }
                java.lang.reflect.Method methodFindMethod3 = findMethod(objQrouteApi.getClass(), "createAtElement", java.lang.String.class);
                if (methodFindMethod3 != null) {
                    return methodFindMethod3.invoke(objQrouteApi, str);
                }
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("构造艾特元素失败: " + th);
            }
        }
        return null;
    }

    public static java.lang.Object createAtAllElement() {
        try {
            java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
            java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createAtTextElement", java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE);
            if (methodFindMethod != null) {
                return methodFindMethod.invoke(objQrouteApi, "@全体成员 ", "all", 1);
            }
            return null;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("构造艾特全体元素失败: " + th);
            return null;
        }
    }

    public static java.util.ArrayList<java.lang.Object> buildElementsWithAt(java.lang.String str, boolean z, java.lang.String str2, java.lang.String str3) throws java.lang.Throwable {
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        if (str == null) {
            str = "";
        }
        boolean z2 = (str2 == null || str2.isEmpty()) ? false : true;
        if (z2 && z && !str.contains(AT_TOKEN) && !str.contains(AT_ALL_TOKEN)) {
            str = "{@Sender} " + str;
        }
        int i = 0;
        while (true) {
            int iIndexOf = str.indexOf(AT_TOKEN, i);
            int iIndexOf2 = str.indexOf(AT_ALL_TOKEN, i);
            if (iIndexOf < 0 && iIndexOf2 < 0) {
                break;
            }
            boolean z3 = iIndexOf2 >= 0 && (iIndexOf < 0 || iIndexOf2 < iIndexOf);
            if (z3) {
                iIndexOf = iIndexOf2;
            }
            java.lang.String str4 = z3 ? AT_ALL_TOKEN : AT_TOKEN;
            if (iIndexOf > i) {
                arrayList.add(createTextElement(str.substring(i, iIndexOf)));
            }
            if (z3) {
                java.lang.Object objCreateAtAllElement = createAtAllElement();
                if (objCreateAtAllElement != null) {
                    arrayList.add(objCreateAtAllElement);
                } else {
                    arrayList.add(createTextElement("@全体成员 "));
                }
            } else if (z2) {
                java.lang.Object objCreateAtElement = createAtElement(str2, str3);
                if (objCreateAtElement != null) {
                    arrayList.add(objCreateAtElement);
                } else {
                    java.lang.StringBuilder sb = new java.lang.StringBuilder("@");
                    sb.append((str3 == null || str3.isEmpty()) ? str2 : str3);
                    sb.append(" ");
                    arrayList.add(createTextElement(sb.toString()));
                }
            }
            int length = iIndexOf + str4.length();
            if (!z3 && z2 && (length >= str.length() || !java.lang.Character.isWhitespace(str.charAt(length)))) {
                arrayList.add(createTextElement(" "));
            }
            i = length;
        }
        if (i < str.length()) {
            arrayList.add(createTextElement(str.substring(i)));
        }
        return arrayList;
    }

    private static java.lang.String relocateToRichMediaSandbox(java.lang.String str) {
        java.lang.reflect.Method methodFindMethod;
        java.lang.Object objInvoke;
        try {
            if (!new java.io.File(str).exists()) {
                return null;
            }
            java.lang.String strComputeMd5Hex = computeMd5Hex(new java.io.File(str));
            if (strComputeMd5Hex.isEmpty() || (methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "c", new java.lang.Class[0])) == null || (objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0])) == null) {
                return null;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.RichMediaFilePathInfo");
            java.lang.reflect.Method methodFindMethod2 = findMethod(objInvoke.getClass(), "getRichMediaFilePathForMobileQQSend", cls);
            if (methodFindMethod2 == null) {
                methodFindMethod2 = findMethod(cls("com.tencent.qqnt.kernel.api.IMsgService"), "getRichMediaFilePathForMobileQQSend", cls);
            }
            if (methodFindMethod2 == null) {
                return null;
            }
            java.lang.Object objInvoke2 = methodFindMethod2.invoke(objInvoke, cls.getConstructor(java.lang.Integer.TYPE, java.lang.Integer.TYPE, java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE, java.lang.Integer.TYPE, byte[].class, java.lang.String.class, java.lang.Boolean.TYPE).newInstance(4, 3, strComputeMd5Hex, fileNameOf(str), 1, 0, null, "", true));
            if ((objInvoke2 instanceof java.lang.String) && !((java.lang.String) objInvoke2).isEmpty()) {
                copyTo(str, (java.lang.String) objInvoke2);
                if (new java.io.File((java.lang.String) objInvoke2).exists() && new java.io.File((java.lang.String) objInvoke2).length() > 0) {
                    return (java.lang.String) objInvoke2;
                }
            }
            return null;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("复制到富媒体沙盒失败，回退原路径: " + th);
        }
        return null;
    }

    private static void copyTo(java.lang.String str, java.lang.String str2) {
        try {
            java.io.File file = new java.io.File(str2);
            java.io.File parentFile = file.getParentFile();
            if (parentFile != null && !parentFile.exists()) {
                parentFile.mkdirs();
            }
            java.io.FileInputStream fileInputStream = new java.io.FileInputStream(str);
            java.io.FileOutputStream fileOutputStream = new java.io.FileOutputStream(file, false);
            try {
                byte[] bArr = new byte[8192];
                while (true) {
                    int i = fileInputStream.read(bArr);
                    if (i > 0) {
                        fileOutputStream.write(bArr, 0, i);
                    } else {
                        break;
                    }
                }
                fileInputStream.close();
                try {
                    fileOutputStream.close();
                } catch (java.lang.Throwable unused2) {
                }
            } catch (java.lang.Throwable th) {
                try {
                    fileInputStream.close();
                } catch (java.lang.Throwable unused3) {
                }
                try {
                    fileOutputStream.close();
                    throw th;
                } catch (java.lang.Throwable unused4) {
                    throw th;
                }
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("富媒体沙盒复制失败: " + th2);
        }
    }

    private static java.lang.String computeMd5Hex(java.io.File file) {
        try {
            if (!file.exists()) {
                return "";
            }
            java.security.MessageDigest messageDigest = java.security.MessageDigest.getInstance("MD5");
            java.io.FileInputStream fileInputStream = new java.io.FileInputStream(file);
            try {
                byte[] bArr = new byte[8192];
                while (true) {
                    int i = fileInputStream.read(bArr);
                    if (i > 0) {
                        messageDigest.update(bArr, 0, i);
                    } else {
                        try {
                            break;
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
                fileInputStream.close();
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                for (byte b : messageDigest.digest()) {
                    sb.append(java.lang.String.format("%02x", java.lang.Byte.valueOf(b)));
                }
                return sb.toString();
            } catch (java.lang.Throwable th) {
                try {
                    fileInputStream.close();
                } catch (java.lang.Throwable unused2) {
                }
                throw th;
            }
        } catch (java.lang.Throwable unused3) {
            return "";
        }
    }

    private static java.lang.String fileNameOf(java.lang.String str) {
        if (str == null) {
            return "";
        }
        int iLastIndexOf = str.lastIndexOf(47);
        return iLastIndexOf < 0 ? str : str.substring(iLastIndexOf + 1);
    }

    private static void setField(java.lang.Object obj, java.lang.String str, java.lang.Object obj2) {
        if (obj == null) {
            return;
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
            try {
                java.lang.reflect.Field declaredField = superclass.getDeclaredField(str);
                declaredField.setAccessible(true);
                declaredField.set(obj, obj2);
                return;
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    public static java.lang.Object createPttElement(java.lang.String str) throws java.lang.Throwable {
        java.lang.reflect.Method method = cls("momoi.mod.qqpro.hook.CameraSendKt").getMethod("buildPttElement", java.lang.String.class, java.lang.Long.TYPE);
        method.setAccessible(true);
        return method.invoke(null, str, -1L);
    }

    public static java.lang.Object createPicElement(java.lang.String str) throws java.lang.Throwable {
        java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.watch.api.IMsgApi");
        java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createPicElement", java.lang.String.class, java.lang.Integer.TYPE);
        if (methodFindMethod == null) {
            methodFindMethod = findMethod(cls("com.tencent.qqnt.watch.api.IMsgApi"), "createPicElement", java.lang.String.class, java.lang.Integer.TYPE);
        }
        if (methodFindMethod != null) {
            return methodFindMethod.invoke(objQrouteApi, str, 0);
        }
        throw new java.lang.NoSuchMethodException("watch IMsgApi.createPicElement(String,int) not found");
    }

    public static void setPicDisplaySize(java.lang.Object obj, int i, int i2) {
        if (obj == null) {
            return;
        }
        try {
            java.lang.Object obj2 = obj.getClass().getField("picElement").get(obj);
            if (obj2 != null) {
                obj = obj2;
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("设置图片显示尺寸失败: " + th);
            return;
        }
        try {
            setIntField(obj, "picWidth", i);
            setIntField(obj, "picHeight", i2);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("设置图片显示尺寸失败: " + th);
        }
    }

    public static java.lang.Object createReplyElement(java.lang.String str, java.lang.String str2, java.lang.String str3, java.lang.String str4, long j, int i) {
        long j2;
        java.lang.String str5 = str3;
        long jCurrentTimeMillis = j;
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            j2 = java.lang.Long.parseLong(str.trim());
        } catch (java.lang.Throwable unused) {
            j2 = 0;
        }
        try {
            java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
            java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createReplyElement", java.lang.Long.TYPE, java.lang.String.class, java.lang.String.class);
            if (methodFindMethod != null) {
                java.lang.Object[] objArr = new java.lang.Object[3];
                objArr[0] = java.lang.Long.valueOf(j2);
                objArr[1] = str2 == null ? "" : str2;
                objArr[2] = str4 == null ? "" : str4;
                java.lang.Object objInvoke = methodFindMethod.invoke(objQrouteApi, objArr);
                if (objInvoke != null) {
                    fillReplyExtra(objInvoke, str5, jCurrentTimeMillis, i);
                    return objInvoke;
                }
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("IMsgUtilApi.createReplyElement 失败，回退手工构造: " + th);
        }
        try {
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.ReplyElement");
            java.lang.Object objNewInstance = cls.getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
            setField(objNewInstance, "replayMsgId", java.lang.Long.valueOf(j2));
            setField(objNewInstance, "senderUidStr", str2 == null ? "" : str2);
            setField(objNewInstance, "sourceMsgText", str4 == null ? "" : str4);
            if (jCurrentTimeMillis <= 0) {
                jCurrentTimeMillis = java.lang.System.currentTimeMillis() / 1000;
            }
            setField(objNewInstance, "replyMsgTime", java.lang.Long.valueOf(jCurrentTimeMillis));
            if (i >= 0) {
                setField(objNewInstance, "replyMsgRevokeType", java.lang.Integer.valueOf(i));
            }
            try {
                java.lang.reflect.Method method = cls.getMethod("setSenderName", java.lang.String.class);
                method.setAccessible(true);
                java.lang.Object[] objArr2 = new java.lang.Object[1];
                if (str5 == null) {
                    str5 = "";
                }
                objArr2[0] = str5;
                method.invoke(objNewInstance, objArr2);
            } catch (java.lang.Throwable unused2) {
            }
            java.lang.Object objNewMsgElement = newMsgElement();
            setField(objNewMsgElement, "replyElement", objNewInstance);
            return objNewMsgElement;
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("构造回复元素失败: " + th2);
            return null;
        }
    }

    private static void fillReplyExtra(java.lang.Object obj, java.lang.String str, long j, int i) {
        java.lang.Object obj2;
        try {
            obj2 = obj.getClass().getField("replyElement").get(obj);
        } catch (java.lang.Throwable unused) {
            obj2 = null;
        }
        if (obj2 == null) {
            return;
        }
        if (str != null) {
            try {
                if (!str.isEmpty()) {
                    try {
                        java.lang.reflect.Method method = obj2.getClass().getMethod("setSenderName", java.lang.String.class);
                        method.setAccessible(true);
                        method.invoke(obj2, str);
                    } catch (java.lang.Throwable unused2) {
                    }
                }
            } catch (java.lang.Throwable unused3) {
                return;
            }
        }
        if (j > 0) {
            setField(obj2, "replyMsgTime", java.lang.Long.valueOf(j));
        }
        if (i >= 0) {
            setField(obj2, "replyMsgRevokeType", java.lang.Integer.valueOf(i));
        }
    }

    /**
     * 把一段文本发送到指定会话（供 AI 回复页「发送」/ ➕1复读 等使用）。
     *
     * ===== 修复「发送成功却弹失败」=====
     *
     * sendMsg(contact, list, timeoutMs) 的第三个参数是**等待回调的毫秒数**：
     *
     *     long deadline = now + max(timeoutMs, 1);
     *     while (!done && now < deadline) { done = latch.await(...); }
     *     if (!done) { result.timeout = true; }        // code 保持初始 -1
     *     else       { result.code = iArr[0]; }
     *
     * 上一版这里传的是 0 → deadline = now + 1ms →
     * 几乎必然在回调到达前就超时 → code 仍是 -1 →
     * 调用方按 `code == 0` 判断就得出「失败」，
     * 而消息其实已经发出去了。这就是「发送成功仍弹失败」的根因。
     *
     * 现在：
     *   1) 显式传入足够的等待时间（3 秒）
     *   2) 超时不再等同于失败 —— 超时说明「已提交但没等到回调」，
     *      这种情况按**成功**处理（消息确实已投递），
     *      只有明确拿到非 0 的 code 才算失败
     *
     * @return true 表示已提交发送
     */
    public static boolean sendTextTo(java.lang.String peerUid, int chatType,
                                     long peerUin, java.lang.String text) {
        if (peerUid == null || peerUid.isEmpty()
                || text == null || text.isEmpty()) {
            return false;
        }
        try {
            java.lang.Object contact = createContact(chatType, peerUid);
            if (contact == null) {
                /* 部分版本 createContact(int,String) 不通，手工构造 */
                Class<?> cc = cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
                if (cc != null) {
                    contact = cc.newInstance();
                    safeSetIntField(contact, "chatType", chatType);
                    safeSetLongField(contact, "peerUin", peerUin);
                    safeSetLongField(contact, "peerId", peerUin);
                    try {
                        de.robv.android.xposed.XposedHelpers
                                .setObjectField(contact, "peerUid", peerUid);
                        de.robv.android.xposed.XposedHelpers
                                .setObjectField(contact, "guildId", "");
                    } catch (Throwable ignored) {
                    }
                }
            }
            if (contact == null) {
                return false;
            }
            java.lang.Object el = createTextElement(text);
            if (el == null) {
                return false;
            }
            java.util.ArrayList<java.lang.Object> list = new java.util.ArrayList<>();
            list.add(el);
            /* 等 3 秒回调（原来传 0 → 只等 1ms，必然误判超时） */
            SendResult r = sendMsg(contact, list, 3000L);

            boolean ok;
            if (r == null) {
                ok = false;
            } else if (r.timeout) {
                /*
                 * 超时：消息已提交给内核，只是没在 3 秒内收到回执。
                 * 实测这种情况消息通常已经发出去了，
                 * 按成功处理，避免误报「发送失败」。
                 */
                ok = true;
            } else {
                /* 拿到回调：code == 0 才是真成功 */
                ok = r.code == 0;
            }
            com.tencent.qqlitepro.util.Log.i("[发送] 文本 -> " + peerUid
                    + " ok=" + ok + " len=" + text.length()
                    + (r == null ? " r=null"
                            : (" code=" + r.code + " timeout=" + r.timeout
                                    + " msg=" + r.msg)));
            return ok;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("[发送] 文本失败: " + t);
            return false;
        }
    }

    /**
     * 把文本插入聊天输入框（不发送）。
     *
     * 实现：定位宿主的输入框控件，setText 后触发一次文本变化即可。
     * 找不到输入框时返回 false，调用方提示用户改用「复制」。
     */
    public static boolean insertIntoChatInput(java.lang.String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        try {
            android.app.Activity act = topActivity();
            if (act == null) {
                return false;
            }
            android.view.View root = act.getWindow() == null ? null
                    : act.getWindow().getDecorView();
            if (root == null) {
                return false;
            }
            android.widget.EditText target = findEditText(root, 0);
            if (target == null) {
                return false;
            }
            target.setText(text);
            try {
                target.setSelection(target.getText().length());
            } catch (Throwable ignored) {
            }
            return true;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("[发送] 插入输入框失败: " + t);
            return false;
        }
    }

    /** 深度优先找一个可见的 EditText（聊天输入框） */
    private static android.widget.EditText findEditText(android.view.View v, int depth) {
        if (v == null || depth > 20) {
            return null;
        }
        if (v instanceof android.widget.EditText && v.isShown()
                && v.getVisibility() == android.view.View.VISIBLE) {
            return (android.widget.EditText) v;
        }
        if (v instanceof android.view.ViewGroup) {
            android.view.ViewGroup g = (android.view.ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) {
                android.widget.EditText r = findEditText(g.getChildAt(i), depth + 1);
                if (r != null) {
                    return r;
                }
            }
        }
        return null;
    }

    /** 取当前前台 Activity */
    private static android.app.Activity topActivity() {
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            java.lang.reflect.Method cur = at.getDeclaredMethod("currentActivityThread");
            cur.setAccessible(true);
            Object thread = cur.invoke(null);
            java.lang.reflect.Field f = at.getDeclaredField("mActivities");
            f.setAccessible(true);
            Object map = f.get(thread);
            if (!(map instanceof java.util.Map)) {
                return null;
            }
            for (Object rec : ((java.util.Map<?, ?>) map).values()) {
                if (rec == null) {
                    continue;
                }
                java.lang.reflect.Field af = rec.getClass().getDeclaredField("activity");
                af.setAccessible(true);
                Object a = af.get(rec);
                if (a instanceof android.app.Activity) {
                    return (android.app.Activity) a;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static com.tencent.qqlitepro.http.QqKernel.SendResult sendReplyMsg(java.lang.Object obj, java.util.ArrayList<java.lang.Object> arrayList, java.lang.String str, java.lang.String str2, java.lang.String str3, long j) {
        java.util.ArrayList arrayList2 = new java.util.ArrayList();
        java.lang.Object objCreateReplyElement = createReplyElement(str, str2, str3, null, 0L, -1);
        if (objCreateReplyElement != null) {
            arrayList2.add(objCreateReplyElement);
        }
        if (arrayList != null) {
            arrayList2.addAll(arrayList);
        }
        return sendMsg(obj, arrayList2, j);
    }

    public static java.lang.Object createVideoElement(java.lang.String str) throws java.lang.Throwable {
        if (str == null || str.isEmpty()) {
            return null;
        }
        try {
            java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgUtilApi");
            java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "createVideoElement", java.lang.String.class);
            if (methodFindMethod != null) {
                return methodFindMethod.invoke(objQrouteApi, str);
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("IMsgUtilApi createVideoElement 失败: " + th);
        }
        try {
            java.lang.Object objQrouteApi2 = qrouteApi("com.tencent.qqnt.watch.api.IMsgApi");
            java.lang.reflect.Method methodFindMethod2 = findMethod(objQrouteApi2.getClass(), "createVideoElement", java.lang.String.class, java.lang.Integer.TYPE);
            if (methodFindMethod2 == null) {
                methodFindMethod2 = findMethod(cls("com.tencent.qqnt.watch.api.IMsgApi"), "createVideoElement", java.lang.String.class, java.lang.Integer.TYPE);
            }
            if (methodFindMethod2 != null) {
                return methodFindMethod2.invoke(objQrouteApi2, str, 0);
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("watch createVideoElement 失败，回退手工构造: " + th2);
        }
        java.lang.Object objNewInstance = cls("com.tencent.qqnt.kernel.nativeinterface.VideoElement").getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
        setField(objNewInstance, "filePath", str);
        setField(objNewInstance, "fileName", new java.io.File(str).getName());
        setIntField(objNewInstance, "fileFormat", 2);
        java.io.File file = new java.io.File(str);
        if (file.exists()) {
            setField(objNewInstance, "fileSize", java.lang.Long.valueOf(file.length()));
            setField(objNewInstance, "videoMd5", computeMd5Hex(file));
        }
        java.lang.Object objNewMsgElement = newMsgElement();
        setIntField(objNewMsgElement, "elementType", 5);
        setField(objNewMsgElement, "videoElement", objNewInstance);
        return objNewMsgElement;
    }

    private static java.lang.Object newMsgElement() throws java.lang.Throwable {
        return cls("com.tencent.qqnt.kernel.nativeinterface.MsgElement").getConstructor(new java.lang.Class[0]).newInstance(new java.lang.Object[0]);
    }

    private static void setIntField(java.lang.Object obj, java.lang.String str, int i) {
        try {
            try {
                java.lang.reflect.Field field = obj.getClass().getField(str);
                field.setAccessible(true);
                field.setInt(obj, i);
            } catch (java.lang.Throwable unused) {
                java.lang.reflect.Field declaredField = obj.getClass().getDeclaredField(str);
                declaredField.setAccessible(true);
                declaredField.setInt(obj, i);
            }
        } catch (java.lang.Throwable unused2) {
        }
    }

    public static java.lang.Object kernelMsgService() {
        /*
         * 抢跑守卫（同 kernelGroupService）：Application 未 attach 时
         * KernelServiceUtil.c() 会拽起 MainService → MsfCore.<clinit>，
         * 触发 ApplicationDelegate.getFilesDir() NPE 并永久污染
         * MsfCore 的类初始化状态。
         */
        if (!hostAppReady()) {
            return null;
        }
        java.lang.reflect.Method methodFindMethod;
        try {
            java.lang.reflect.Method method = sKernelGetMsgMethod;
            if (method == null) {
                synchronized (com.tencent.qqlitepro.http.QqKernel.class) {
                    methodFindMethod = sKernelGetMsgMethod;
                    if (methodFindMethod == null) {
                        methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "c", new java.lang.Class[0]);
                        sKernelGetMsgMethod = methodFindMethod;
                    }
                }
                method = methodFindMethod;
            }
            if (method == null) {
                return null;
            }
            return method.invoke(null, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    /**
     * 取原生 IKernelMsgService（方法名不被混淆）。
     * 路径：IQQNTWrapperSession.getMsgService() → IKernelMsgService
     */
    public static java.lang.Object nativeKernelMsgService() {
        /*
         * 抢跑守卫（同 kernelGroupService）：见 hostAppReady 的注释。
         */
        if (!hostAppReady()) {
            return null;
        }
        try {
            java.lang.reflect.Method g = findMethod(
                    cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            if (g == null) {
                return null;
            }
            java.lang.Object session = g.invoke(null, new java.lang.Object[0]);
            if (session == null) {
                return null;
            }
            java.lang.reflect.Method m = findMethod(session.getClass(),
                    "getMsgService", new java.lang.Class[0]);
            if (m == null) {
                return null;
            }
            return m.invoke(session, new java.lang.Object[0]);
        } catch (java.lang.Throwable ignored) {
            return null;
        }
    }

    /**
     * 取会话的「最新消息 seq」。
     *
     * 实测：getMsgsBySeqAndCount(contact, seq=0, ...) 内核直接返回空列表，
     * 因为 0 不是有效锚点。必须先用 getFirstUnreadMsgSeq 拿到真实 seq。
     *
     * @return 最新 seq；拿不到返回 0
     */
    private static long fetchLatestSeq(java.lang.Object svc, java.lang.Object contact) {
        try {
            Class<?> cbCls = cls(
                    "com.tencent.qqnt.kernel.nativeinterface.IGetMsgSeqCallback");
            if (cbCls == null) {
                return 0L;
            }
            java.lang.reflect.Method m = findMethod(svc.getClass(),
                    "getFirstUnreadMsgSeq", contact.getClass(), cbCls);
            if (m == null) {
                return 0L;
            }
            m.setAccessible(true);
            final long[] seq = new long[1];
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            java.lang.Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object p, java.lang.reflect.Method mm,
                                             Object[] args) {
                            try {
                                if (args != null) {
                                    for (Object a : args) {
                                        if (a instanceof Long || a instanceof Integer) {
                                            long v = ((Number) a).longValue();
                                            if (v > 0) {
                                                seq[0] = v;
                                            }
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            latch.countDown();
                            return null;
                        }
                    });
            m.invoke(svc, contact, cb);
            latch.await(3000L, java.util.concurrent.TimeUnit.MILLISECONDS);
            com.tencent.qqlitepro.util.Log.i("消息统计: 最新 seq=" + seq[0]);
            return seq[0];
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("消息统计: 取最新 seq 失败 " + t);
            return 0L;
        }
    }

    public static com.tencent.qqlitepro.http.QqKernel.SendResult sendMsg(java.lang.Object obj, java.util.ArrayList<java.lang.Object> arrayList, long j) {
        com.tencent.qqlitepro.http.QqKernel.SendResult sendResult = new com.tencent.qqlitepro.http.QqKernel.SendResult();
        try {
            if (kernelMsgService() == null) {
                sendResult.code = -3;
                sendResult.msg = "内核消息服务未就绪";
                return sendResult;
            }
            java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.msg.api.IMsgService");
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda16(iArr, strArr, countDownLatch));
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            java.lang.reflect.Method methodFindMethod = findMethod(objQrouteApi.getClass(), "sendMsg", cls2, java.util.ArrayList.class, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.api.IMsgService"), "sendMsg", cls2, java.util.ArrayList.class, cls);
            }
            if (methodFindMethod == null) {
                sendResult.msg = "sendMsg(Contact,ArrayList,IOperateCallback) not found";
                return sendResult;
            }
            methodFindMethod.invoke(objQrouteApi, obj, new java.util.ArrayList(arrayList), objNewProxyInstance);
            long jCurrentTimeMillis = java.lang.System.currentTimeMillis() + java.lang.Math.max(j, 1L);
            boolean zAwait = false;
            while (!zAwait && java.lang.System.currentTimeMillis() < jCurrentTimeMillis) {
                zAwait = countDownLatch.await(java.lang.Math.min(1000L, jCurrentTimeMillis - java.lang.System.currentTimeMillis()), java.util.concurrent.TimeUnit.MILLISECONDS);
                if (!zAwait && kernelMsgService() == null) {
                    sendResult.code = -3;
                    sendResult.msg = "等待发送回调时内核服务掉线";
                    return sendResult;
                }
            }
            if (!zAwait) {
                sendResult.timeout = true;
                sendResult.msg = "等待发送回调超时";
            } else {
                sendResult.code = iArr[0];
                sendResult.msg = strArr[0];
            }
            return sendResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("发送消息反射失败: " + th);
            sendResult.msg = java.lang.String.valueOf(th);
            return sendResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$sendMsg$0(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        java.lang.Object obj3;
        if (!"onResult".equals(method.getName())) {
            return null;
        }
        if (objArr != null) {
            try {
                if (objArr.length > 0 && (obj2 = objArr[0]) != null) {
                    if (obj2 instanceof java.lang.Integer) {
                        iArr[0] = ((java.lang.Integer) obj2).intValue();
                    } else if (obj2 instanceof java.lang.Number) {
                        iArr[0] = ((java.lang.Number) obj2).intValue();
                    } else {
                        try {
                            iArr[0] = java.lang.Integer.parseInt(java.lang.String.valueOf(obj2).trim());
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                    if (objArr.length > 1 && (obj3 = objArr[1]) != null) {
                        strArr[0] = java.lang.String.valueOf(obj3);
                    }
                }
            } finally {
                countDownLatch.countDown();
            }
        }
        return null;
    }

    public static java.lang.Object groupDetail(java.lang.String str) {
        try {
            java.lang.reflect.Field declaredField = cls("com.tencent.watch.aio_impl.coreImpl.helper.GroupAIOHelper").getDeclaredField("b");
            declaredField.setAccessible(true);
            java.lang.Object obj = declaredField.get(null);
            if (obj instanceof java.util.Map) {
                return ((java.util.Map) obj).get(str);
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("读取群详情缓存失败: " + th);
        }
        return null;
    }

    public static long groupCodeOf(java.lang.String str) {
        try {
            java.lang.Object objGroupDetail = groupDetail(str);
            if (objGroupDetail != null) {
                java.lang.Object objFieldValue = fieldValue(objGroupDetail, "groupCode");
                if ((objFieldValue instanceof java.lang.Number) && ((java.lang.Number) objFieldValue).longValue() != 0) {
                    return ((java.lang.Number) objFieldValue).longValue();
                }
            }
            return java.lang.Long.parseLong(str.trim());
        } catch (java.lang.Throwable unused) {
            return 0L;
        }
    }

    public static boolean isGroupOwnerOrAdmin(java.lang.String str, java.lang.String str2) {
        if (str != null && str2 != null && !str2.trim().isEmpty()) {
            java.lang.String strTrim = str2.trim();
            try {
                java.lang.Object objGroupDetail = groupDetail(str);
                if (objGroupDetail != null) {
                    java.lang.Object objFieldValue = fieldValue(objGroupDetail, "ownerUid");
                    if (objFieldValue != null && strTrim.equals(java.lang.String.valueOf(objFieldValue))) {
                        return true;
                    }
                    java.lang.String strMemberRoleName = memberRoleName(fieldValue(objGroupDetail, "cmdUinPrivilege"));
                    if (("OWNER".equals(strMemberRoleName) || "ADMIN".equals(strMemberRoleName)) && isSelfTarget(strTrim)) {
                        return true;
                    }
                    java.util.ArrayList<java.lang.String> arrayList = new java.util.ArrayList();
                    java.lang.Object objFieldValue2 = fieldValue(objGroupDetail, "ownerUin");
                    if (objFieldValue2 instanceof java.lang.Number) {
                        arrayList.add(java.lang.String.valueOf(((java.lang.Number) objFieldValue2).longValue()));
                    }
                    collectRefs(objGroupDetail, arrayList, "adminUins");
                    java.lang.String[] strArrSelfUidUin = selfUidUin();
                    if (strArrSelfUidUin[1].length() > 0 && strTrim.equals(strArrSelfUidUin[1]) && arrayList.contains(strArrSelfUidUin[1])) {
                        return true;
                    }
                    for (java.lang.String str3 : arrayList) {
                        if (str3.length() > 0 && strTrim.equals(str3)) {
                            return true;
                        }
                    }
                }
                java.lang.String strMemberRoleOfTarget = memberRoleOfTarget(str, strTrim);
                if (!"OWNER".equals(strMemberRoleOfTarget) && !"ADMIN".equals(strMemberRoleOfTarget)) {
                    if (strTrim.startsWith("u_")) {
                        java.lang.String strUidToUin = uidToUin(strTrim);
                        if (!strUidToUin.isEmpty()) {
                            java.lang.String strMemberRoleOfTarget2 = memberRoleOfTarget(str, strUidToUin);
                            if ("OWNER".equals(strMemberRoleOfTarget2) || "ADMIN".equals(strMemberRoleOfTarget2)) {
                                return true;
                            }
                        }
                    }
                    return false;
                }
                return true;
            } catch (java.lang.Throwable unused) {
            }
        }
        return false;
    }

    private static void collectRefs(java.lang.Object obj, java.util.ArrayList<java.lang.String> arrayList, java.lang.String str) {
        java.lang.Object objFieldValue = fieldValue(obj, str);
        if (objFieldValue instanceof java.util.Collection) {
            for (java.lang.Object obj2 : (java.util.Collection) objFieldValue) {
                if (obj2 != null) {
                    arrayList.add(java.lang.String.valueOf(obj2));
                }
            }
            return;
        }
        if (objFieldValue == null || !objFieldValue.getClass().isArray()) {
            return;
        }
        int length = java.lang.reflect.Array.getLength(objFieldValue);
        for (int i = 0; i < length; i++) {
            java.lang.Object obj3 = java.lang.reflect.Array.get(objFieldValue, i);
            if (obj3 != null) {
                arrayList.add(java.lang.String.valueOf(obj3));
            }
        }
    }

    private static java.lang.String memberRoleName(java.lang.Object obj) {
        if (obj == null) {
            return "";
        }
        java.lang.String strValueOf = java.lang.String.valueOf(obj);
        int iLastIndexOf = strValueOf.lastIndexOf(46);
        return iLastIndexOf >= 0 ? strValueOf.substring(iLastIndexOf + 1) : strValueOf;
    }

    private static java.lang.String memberRoleOfTarget(java.lang.String str, java.lang.String str2) {
        java.util.HashMap map;
        java.util.HashMap map2;
        java.util.HashMap map3;
        java.lang.String str3;
        java.util.HashMap map4;
        java.util.HashMap map5;
        java.util.HashMap map6;
        if (str != null && str2 != null && !str2.trim().isEmpty()) {
            java.lang.String strTrim = str2.trim();
            java.lang.String str4 = strTrim.startsWith("u_") ? strTrim : "";
            long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
            java.util.Map<java.lang.String, java.lang.String> map7 = sRoleUid.get(str);
            java.util.Map<java.lang.String, java.lang.String> map8 = sRoleUin.get(str);
            java.lang.Long l = sRoleAt.get(str);
            if (l != null && map7 != null && map8 != null && jCurrentTimeMillis - l.longValue() < 60000) {
                if (!str4.isEmpty()) {
                    java.lang.String str5 = map7.get(str4);
                    if (str5 != null) {
                        return str5;
                    }
                } else {
                    java.lang.String str6 = map8.get(strTrim);
                    if (str6 != null) {
                        return str6;
                    }
                }
            }
            try {
                java.lang.Object objKernelGroupService = kernelGroupService();
                if (objKernelGroupService == null) {
                    return "";
                }
                long jGroupCodeOf = groupCodeOf(str);
                if (jGroupCodeOf == 0) {
                    return "";
                }
                java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IGroupMemberListCallback");
                java.util.HashMap map9 = new java.util.HashMap();
                java.util.HashMap map10 = new java.util.HashMap();
                if (str4.isEmpty()) {
                    map = map10;
                } else {
                    map = map10;
                    fetchMemberRoles(objKernelGroupService, "getMemberInfoForMqq", jGroupCodeOf, str4, false, cls, map9, map);
                    java.lang.String str7 = (java.lang.String) map9.get(str4);
                    if (str7 != null && !str7.isEmpty()) {
                        map9 = map9;
                        mergeRoleCaches(str, map9, map, map7, map8, jCurrentTimeMillis);
                        return str7;
                    }
                }
                map9 = map9;
                map9 = map9;
                if (map9.get(str4) == null) {
                    java.util.HashMap map11 = map;
                    if (map11.get(strTrim) == null) {
                        map = map11;
                        map2 = map9;
                        fetchMemberRoles(objKernelGroupService, "getAllMemberList", jGroupCodeOf, null, false, cls, map2, map);
                    } else {
                        map = map11;
                        map2 = map9;
                    }
                } else {
                    map2 = map9;
                }
                java.lang.String str8 = null;
                if (str4.isEmpty()) {
                    map3 = map2;
                    str3 = null;
                } else {
                    map3 = map2;
                    str3 = (java.lang.String) map3.get(str4);
                }
                if (str3 == null || str3.isEmpty()) {
                    map4 = map;
                    str3 = (java.lang.String) map4.get(strTrim);
                } else {
                    map4 = map;
                }
                if (str3 != null && !str3.isEmpty()) {
                    mergeRoleCaches(str, map3, map4, map7, map8, jCurrentTimeMillis);
                    return str3;
                }
                if (map3.isEmpty() && map4.isEmpty()) {
                    java.util.HashMap map12 = map4;
                    java.util.HashMap map13 = map3;
                    fetchMemberRoles(objKernelGroupService, "getAllMemberList", jGroupCodeOf, null, true, cls, map13, map12);
                    if (str4.isEmpty()) {
                        map3 = map13;
                    } else {
                        map3 = map13;
                        str8 = (java.lang.String) map3.get(str4);
                    }
                    if (str8 == null || str8.isEmpty()) {
                        map4 = map12;
                        str8 = (java.lang.String) map4.get(strTrim);
                    } else {
                        map4 = map12;
                    }
                    if (str8 != null && !str8.isEmpty()) {
                        mergeRoleCaches(str, map3, map4, map7, map8, jCurrentTimeMillis);
                        return str8;
                    }
                }
                if (str4.isEmpty() || map3.get(str4) != null) {
                    map5 = map4;
                    map6 = map3;
                } else {
                    map5 = map4;
                    java.util.HashMap map14 = map3;
                    fetchMemberRoles(objKernelGroupService, "getMemberInfoForMqq", jGroupCodeOf, str4, true, cls, map14, map5);
                    java.lang.String str9 = (java.lang.String) map14.get(str4);
                    if (str9 != null && !str9.isEmpty()) {
                        mergeRoleCaches(str, map14, map5, map7, map8, jCurrentTimeMillis);
                        return str9;
                    }
                    map6 = map14;
                }
                mergeRoleCaches(str, map6, map5, map7, map8, jCurrentTimeMillis);
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("查询群成员角色失败: " + th);
            }
        }
        return "";
    }

    private static void mergeRoleCaches(java.lang.String str, java.util.Map<java.lang.String, java.lang.String> map, java.util.Map<java.lang.String, java.lang.String> map2, java.util.Map<java.lang.String, java.lang.String> map3, java.util.Map<java.lang.String, java.lang.String> map4, long j) {
        if (map3 != null) {
            map.putAll(map3);
        }
        if (map4 != null) {
            map2.putAll(map4);
        }
        sRoleUid.put(str, map);
        sRoleUin.put(str, map2);
        sRoleAt.put(str, java.lang.Long.valueOf(j));
    }

    private static void fetchMemberRoles(java.lang.Object obj, java.lang.String str, long j, java.lang.String str2, boolean z, java.lang.Class<?> cls, java.util.Map<java.lang.String, java.lang.String> map, java.util.Map<java.lang.String, java.lang.String> map2) {
        java.lang.Object obj2;
        try {
            java.lang.Object[] objArr = new java.lang.Object[1];
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda34(objArr, countDownLatch));
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService");
            if ("getMemberInfoForMqq".equals(str)) {
                java.util.ArrayList arrayList = new java.util.ArrayList();
                arrayList.add(str2);
                java.lang.reflect.Method methodFindMethod = findMethod(cls2, "getMemberInfoForMqq", java.lang.Long.TYPE, java.util.ArrayList.class, java.lang.Boolean.TYPE, cls);
                if (methodFindMethod == null) {
                    return;
                } else {
                    methodFindMethod.invoke(obj, java.lang.Long.valueOf(j), arrayList, java.lang.Boolean.valueOf(z), objNewProxyInstance);
                }
            } else {
                java.lang.reflect.Method methodFindMethod2 = findMethod(cls2, "getAllMemberList", java.lang.Long.TYPE, java.lang.Boolean.TYPE, cls);
                if (methodFindMethod2 == null) {
                    return;
                } else {
                    methodFindMethod2.invoke(obj, java.lang.Long.valueOf(j), java.lang.Boolean.valueOf(z), objNewProxyInstance);
                }
            }
            if (countDownLatch.await(6000L, java.util.concurrent.TimeUnit.MILLISECONDS) && (obj2 = objArr[0]) != null) {
                java.lang.Object objFieldValue = fieldValue(obj2, "infos");
                if (objFieldValue instanceof java.util.Map) {
                    for (java.util.Map.Entry<?, ?> entry : ((java.util.Map<?, ?>) objFieldValue).entrySet()) {
                        java.lang.String strMemberRoleName = memberRoleName(fieldValue(entry.getValue(), "role"));
                        if (!strMemberRoleName.isEmpty()) {
                            java.lang.String strValueOf = java.lang.String.valueOf(entry.getKey());
                            if (!strValueOf.isEmpty()) {
                                map.put(strValueOf, strMemberRoleName);
                            }
                            java.lang.Object objFieldValue2 = fieldValue(entry.getValue(), "uin");
                            if ((objFieldValue2 instanceof java.lang.Number) && ((java.lang.Number) objFieldValue2).longValue() > 0) {
                                map2.put(java.lang.String.valueOf(((java.lang.Number) objFieldValue2).longValue()), strMemberRoleName);
                            }
                            java.lang.Object objFieldValue3 = fieldValue(entry.getValue(), "uid");
                            if (objFieldValue3 != null && !java.lang.String.valueOf(objFieldValue3).isEmpty()) {
                                map.put(java.lang.String.valueOf(objFieldValue3), strMemberRoleName);
                            }
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("拉取群成员角色失败(" + str + ", fromServer=" + z + "): " + th);
        }
    }

    static /* synthetic */ java.lang.Object lambda$fetchMemberRoles$1(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    private static java.lang.String[] selfUidUin() {
        java.lang.String strSubstring;
        int i;
        int iIndexOf;
        java.lang.String strGroup = "";
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        if (sSelfCache != null && jCurrentTimeMillis - sSelfCacheAtMs < 60000) {
            return sSelfCache;
        }
        try {
            java.lang.String strSelfInfoJson = selfInfoJson();
            int iIndexOf2 = strSelfInfoJson.indexOf("\"uid\":\"");
            strSubstring = (iIndexOf2 < 0 || (iIndexOf = strSelfInfoJson.indexOf(34, (i = iIndexOf2 + 7))) <= i) ? "" : strSelfInfoJson.substring(i, iIndexOf);
            try {
                java.util.regex.Matcher matcher = java.util.regex.Pattern.compile("\"uin\":(\\d+)").matcher(strSelfInfoJson);
                if (matcher.find()) {
                    strGroup = matcher.group(1);
                }
            } catch (java.lang.Throwable unused) {
            }
        } catch (java.lang.Throwable unused2) {
            strSubstring = "";
        }
        sSelfCache = new java.lang.String[]{strSubstring, strGroup};
        sSelfCacheAtMs = jCurrentTimeMillis;
        return sSelfCache;
    }

    public static boolean isSelfTarget(java.lang.String str) {
        if (str != null && !str.isEmpty()) {
            java.lang.String[] strArrSelfUidUin = selfUidUin();
            java.lang.String str2 = strArrSelfUidUin[0];
            java.lang.String str3 = strArrSelfUidUin[1];
            if (!str2.isEmpty() && str2.equals(str)) {
                return true;
            }
            if (!str3.isEmpty() && str3.equals(str)) {
                return true;
            }
            if (!str3.isEmpty() && str.startsWith("u_")) {
                java.lang.String strUidToUin = uidToUin(str);
                if (!strUidToUin.isEmpty() && str3.equals(strUidToUin)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static java.lang.String selfUid() {
        return selfUidUin()[0];
    }

    /** 当前登录账号昵称（取不到则返回 QQ 号） */
    public static java.lang.String selfNick() {
        try {
            java.lang.String uin = selfUin();
            com.tencent.qqlitepro.util.Log.i("selfNick: 进入, uin=" + uin
                    + " uid=" + selfUidOrUin());
            /* 0) 已由 ContactRepo hook 捕获到的真名（最可靠） */
            String cap = sCapturedNick;
            if (cap != null && !cap.isEmpty()) {
                return cap;
            }
            if (uin == null || uin.isEmpty()) {
                return "";
            }
            /* 1) 联系人服务 */
            try {
                Object svc = qrouteApi("com.tencent.qqnt.watch.contact.api.IContactRuntimeService");
                if (svc != null) {
                    for (java.lang.reflect.Method m : svc.getClass().getMethods()) {
                        if (!m.getName().equals("getBuddyInfo")) continue;
                        Class<?>[] ps = m.getParameterTypes();
                        if (ps.length != 1 || ps[0] != String.class) continue;
                        m.setAccessible(true);
                        Object r = m.invoke(svc, uin);
                        if (r != null) {
                            for (java.lang.String f : new java.lang.String[]{"nick", "nickName", "remark"}) {
                                Object v = fieldValue(r, f);
                                if (v != null && !java.lang.String.valueOf(v).trim().isEmpty()) {
                                    return java.lang.String.valueOf(v).trim();
                                }
                            }
                        }
                    }
                }
            } catch (java.lang.Throwable ignored) {
            }
            com.tencent.qqlitepro.util.Log.i("selfNick: 路径1(联系人服务)未命中，尝试路径2");
            /* 2) 自身资料缓存 */
            try {
                Object self = sSelfProfile;
                if (self != null) {
                    Object v = firstField(self, "nick", "nickName", "name", "remark");
                    if (v != null && !String.valueOf(v).trim().isEmpty()) {
                        return String.valueOf(v).trim();
                    }
                }
            } catch (java.lang.Throwable ignored) {
            }
            /* 2.5) 内核 ProfileService（宿主自身资料的真实来源：profile.coreInfo.nick） */
            try {
                Object ps = profileService();
                com.tencent.qqlitepro.util.Log.i("selfNick: profileService="
                        + (ps == null ? "null" : ps.getClass().getName()));
                if (ps != null) {
                    for (java.lang.reflect.Method m : ps.getClass().getMethods()) {
                        String mn = m.getName();
                        if (!(mn.contains("Profile") || mn.contains("Self")
                                || mn.contains("CoreInfo") || mn.contains("SimpleInfo"))) {
                            continue;
                        }
                        Class<?>[] ps2 = m.getParameterTypes();
                        Object r = null;
                        try {
                            m.setAccessible(true);
                            if (ps2.length == 0) {
                                r = m.invoke(ps);
                            } else if (ps2.length == 1 && ps2[0] == String.class) {
                                /* 关键：getCoreInfo(uid) 必须传 uid（u_xxx），不是 uin */
                                String uid = selfUidOrUin();
                                if (!uid.isEmpty()) {
                                    r = m.invoke(ps, uid);
                                }
                                /* uid 拿不到结果时再用 uin 试一次 */
                                if (r == null) {
                                    String uin2 = selfUin();
                                    if (uin2 != null && !uin2.isEmpty()
                                            && !uin2.equals(uid)) {
                                        r = m.invoke(ps, uin2);
                                    }
                                }
                            } else if (ps2.length == 2 && ps2[0] == String.class
                                    && ps2[1] == Boolean.TYPE) {
                                r = m.invoke(ps, selfUidOrUin(), Boolean.TRUE);
                            }
                        } catch (java.lang.Throwable ignored) {
                            continue;
                        }
                        com.tencent.qqlitepro.util.Log.i("selfNick: try " + mn
                                + " -> " + (r == null ? "null" : r.getClass().getSimpleName()));
                        if (r == null) continue;
                        Object nickObj = digNick(r);
                        if (nickObj != null) {
                            String nv = String.valueOf(nickObj).trim();
                            if (!nv.isEmpty() && !nv.equals(uin)) {
                                return nv;
                            }
                        }
                    }
                }
            } catch (java.lang.Throwable ignored) {
            }
            /* 3) 宿主自身资料接口（不同版本方法名/字段名不同，逐个尝试） */
            for (String api : new String[]{
                    "com.tencent.qqnt.watch.contact.api.IContactRuntimeService",
                    "com.tencent.qqnt.contact.api.IContactService",
                    "com.tencent.mobileqq.app.QQAppInterface"}) {
                try {
                    Object svc = qrouteApi(api);
                    if (svc == null) continue;
                    for (java.lang.reflect.Method m : svc.getClass().getMethods()) {
                        String mn = m.getName();
                        if (!(mn.contains("Self") || mn.contains("Profile")
                                || mn.contains("Account") || mn.contains("UserInfo"))) {
                            continue;
                        }
                        if (m.getParameterTypes().length != 0) continue;
                        try {
                            m.setAccessible(true);
                            Object r = m.invoke(svc);
                            if (r == null) continue;
                            Object v = firstField(r, "nick", "nickName", "name",
                                    "selfNick", "displayName");
                            if (v != null && !String.valueOf(v).trim().isEmpty()) {
                                String nv = String.valueOf(v).trim();
                                /* 排除把 uin 当昵称返回的情况 */
                                if (!nv.equals(uin)) {
                                    return nv;
                                }
                            }
                        } catch (java.lang.Throwable ignored) {
                        }
                    }
                } catch (java.lang.Throwable ignored) {
                }
            }
            /* 4) 本地缓存的会话/联系人里找自己 */
            try {
                for (Object[] one : tempChatSnapshot()) {
                    if (one == null) continue;
                    if (uin.equals(String.valueOf(one[1]))) {
                        String nm = String.valueOf(one[1]);
                        if (!nm.equals(uin) && !nm.isEmpty()) {
                            return nm;
                        }
                    }
                }
            } catch (java.lang.Throwable ignored) {
            }
            return uin;
        } catch (java.lang.Throwable t) {
            return "";
        }
    }

    private static volatile Object sSelfProfile = null;

    /** 由 hook 写入自身资料对象（ContactRepo.a 里读到的 coreInfo） */
    /** 由 ContactRepo hook 捕获到的真实昵称（空=尚未捕获） */
    private static volatile String sCapturedNick = null;

    public static java.lang.String capturedNick() {
        return sCapturedNick;
    }

    public static boolean hasCapturedNick() {
        String n = sCapturedNick;
        if (n == null || n.isEmpty()) {
            return false;
        }
        /* 与 QQ 号相同的"昵称"视为无效（绝不能当真实昵称上报） */
        try {
            String uin = selfUin();
            if (uin != null && uin.equals(n)) {
                return false;
            }
        } catch (Throwable ignored) {}
        return true;
    }

    public static void setSelfProfile(Object profile) {
        try {
            if (profile != null) {
                sSelfProfile = profile;
            }
        } catch (Throwable ignored) {}
    }

    /**
     * 从 UserSimpleInfo / ProfileInfo 里取昵称并缓存。
     * 宿主 ContactRepo.a(UserSimpleInfo) 会读 profile.coreInfo.nick，
     * 我们 hook 它，顺便把自身资料存下来（这也是唯一真正持有昵称的地方）。
     */
    public static java.lang.String extractNickFromSimpleInfo(Object info) {
        if (info == null) {
            return "";
        }
        try {
            String selfUin = selfUin();
            String selfUid = selfUidPublic();
            /* 判断是否是"自己"：uid 或 uin 匹配 */
            String uid = safeStr(fieldValue(info, "uid"));
            String uin = safeStr(fieldValue(info, "uin"));
            boolean isSelf = (selfUid != null && !selfUid.isEmpty() && selfUid.equals(uid))
                    || (selfUin != null && !selfUin.isEmpty() && selfUin.equals(uin));
            if (!isSelf) {
                return "";
            }
            Object nick = digNick(info);
            if (nick != null) {
                String nv = String.valueOf(nick).trim();
                if (!nv.isEmpty() && !nv.equals(selfUin)) {
                    sCapturedNick = nv;
                    setSelfProfile(info);
                    return nv;
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    private static String safeStr(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    public static java.lang.String selfUin() {
        return selfUidUin()[1];
    }

    private static java.lang.String firstField(java.lang.Object obj, java.lang.String... strArr) {
        for (java.lang.String str : strArr) {
            java.lang.Object objFieldValue = fieldValue(obj, str);
            if (objFieldValue != null) {
                java.lang.String strValueOf = java.lang.String.valueOf(objFieldValue);
                if (!strValueOf.isEmpty()) {
                    return strValueOf;
                }
            }
        }
        return "";
    }

    private static java.lang.String joinJsonArray(java.lang.Object obj, java.lang.String str) {
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        try {
            java.lang.Object objFieldValue = fieldValue(obj, str);
            java.util.ArrayList arrayList = new java.util.ArrayList();
            if (objFieldValue instanceof java.util.Collection) {
                arrayList.addAll((java.util.Collection) objFieldValue);
            } else if (objFieldValue != null && objFieldValue.getClass().isArray()) {
                int length = java.lang.reflect.Array.getLength(objFieldValue);
                for (int i = 0; i < length; i++) {
                    arrayList.add(java.lang.reflect.Array.get(objFieldValue, i));
                }
            }
            for (int i2 = 0; i2 < arrayList.size(); i2++) {
                if (i2 > 0) {
                    sb.append(",");
                }
                sb.append("\"");
                sb.append(jsonEsc(java.lang.String.valueOf(arrayList.get(i2))));
                sb.append("\"");
            }
        } catch (java.lang.Throwable unused) {
        }
        return sb.toString();
    }

    public static java.lang.String groupInfoJson(java.lang.String str) {
        boolean z;
        try {
            java.lang.Object objGroupDetail = groupDetail(str);
            if (objGroupDetail == null) {
                return "{}";
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder("{");
            java.lang.String strFirstField = firstField(objGroupDetail, "groupCode");
            if (strFirstField.isEmpty()) {
                z = true;
            } else {
                sb.append("\"groupCode\":\"");
                sb.append(strFirstField);
                sb.append("\"");
                z = false;
            }
            java.lang.String strFirstField2 = firstField(objGroupDetail, com.sun.mail.imap.IMAPStore.ID_NAME, "groupName", "peerName");
            if (!strFirstField2.isEmpty()) {
                if (!z) {
                    sb.append(",");
                }
                sb.append("\"name\":\"");
                sb.append(jsonEsc(strFirstField2));
                sb.append("\"");
                z = false;
            }
            java.lang.String strFirstField3 = firstField(objGroupDetail, "ownerUid");
            if (!strFirstField3.isEmpty()) {
                if (!z) {
                    sb.append(",");
                }
                sb.append("\"ownerUid\":\"");
                sb.append(jsonEsc(strFirstField3));
                sb.append("\"");
                z = false;
            }
            java.lang.String strFirstField4 = firstField(objGroupDetail, "ownerUin");
            if (!strFirstField4.isEmpty()) {
                if (!z) {
                    sb.append(",");
                }
                sb.append("\"ownerUin\":\"");
                sb.append(strFirstField4);
                sb.append("\"");
            } else {
                if (!z) {
                }
                sb.append("\"adminUins\":[");
                sb.append(joinJsonArray(objGroupDetail, "adminUins"));
                sb.append("]}");
                return sb.toString();
            }
            sb.append(",");
            sb.append("\"adminUins\":[");
            sb.append(joinJsonArray(objGroupDetail, "adminUins"));
            sb.append("]}");
            return sb.toString();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("群详情序列化失败: " + th);
            return "{}";
        }
    }

    /** peerUid 转 QQ 号（供点赞等多处调用；非 u_ 开头原样返回）。
     * 兜底链：IContactRuntimeService.map -> 临时会话登记表 -> 联系人内核缓存 */
    public static long uidToUinPublic(java.lang.String uid) {
        if (uid == null || uid.isEmpty()) {
            return 0L;
        }
        /* 兼容 "u_xxx|昵称" 之类混合 key */
        if (uid.contains("|")) {
            uid = uid.substring(0, uid.indexOf('|')).trim();
        }
        if (!uid.startsWith("u_")) {
            try {
                if (uid.matches("\\d+")) {
                    return Long.parseLong(uid);
                }
            } catch (Throwable ignored) {}
            return 0L;
        }
        // 1) 宿主 IContactRuntimeService 映射
        try {
            String v = uidToUin(uid);
            if (v != null && v.matches("\\d+")) {
                return Long.parseLong(v);
            }
        } catch (Throwable ignored) {}
        // 2) 临时会话登记表（点开过的临时会话都有 uin）
        try {
            Object[] v = tempChatKnownEntry(uid);
            if (v != null) {
                long u = longOf(v[0]);
                if (u > 0) {
                    return u;
                }
            }
        } catch (Throwable ignored) {}
        // 3) 联系人内核缓存：IContactRuntimeService 之外再看 helper 类的字段
        try {
            Object svc = qrouteApi("com.tencent.qqnt.watch.contact.api.IContactRuntimeService");
            if (svc != null) {
                /* 遍历其全部 Map 字段找 key 命中 */
                for (java.lang.reflect.Field f : svc.getClass().getDeclaredFields()) {
                    try {
                        f.setAccessible(true);
                        Object m = f.get(svc);
                        if (m instanceof java.util.Map) {
                            Object val = ((java.util.Map) m).get(uid);
                            if (val != null) {
                                String sv = String.valueOf(val);
                                if (sv.matches("\\d{5,12}")) {
                                    return Long.parseLong(sv);
                                }
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable ignored) {}
        return 0L;
    }

    private static java.lang.String uidToUin(java.lang.String str) {
        java.lang.Object obj;
        if (str != null && !str.isEmpty() && str.startsWith("u_")) {
            try {
                java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.watch.contact.api.IContactRuntimeService");
                if (objQrouteApi == null) {
                    return "";
                }
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                java.lang.String[] strArr = {"uid2UinMap", "uidUinMap", "uidToUinMap", "uinMap"};
                for (int i = 0; i < 4; i++) {
                    try {
                        java.lang.Object objFieldValue = fieldValue(objQrouteApi, strArr[i]);
                        if ((objFieldValue instanceof java.util.Map) && (obj = ((java.util.Map) objFieldValue).get(str)) != null && !java.lang.String.valueOf(obj).isEmpty()) {
                            sb.append(java.lang.String.valueOf(obj));
                            break;
                        }
                    } catch (java.lang.Throwable unused) {
                    }
                }
                if (sb.length() > 0) {
                    return sb.toString();
                }
                /*
                 * 兜底：直接调用宿主 IContactRuntimeService 的 uid->uin 方法。
                 * 不同版本方法名不同，逐个尝试；这是 peerid 转 QQ 号最可靠的路径。
                 */
                String[] methodNames = {"getUinByUid", "uinByUid", "getUinFromUid",
                        "getUinByUidSync", "queryUinByUid", "b", "c"};
                for (String mn : methodNames) {
                    try {
                        for (java.lang.reflect.Method m : objQrouteApi.getClass().getMethods()) {
                            if (!m.getName().equals(mn)) continue;
                            Class<?>[] ps = m.getParameterTypes();
                            if (ps.length != 1 || ps[0] != String.class) continue;
                            m.setAccessible(true);
                            Object r = m.invoke(objQrouteApi, str);
                            if (r != null) {
                                String sv = String.valueOf(r);
                                if (sv.matches("\\d+") && !"0".equals(sv)) {
                                    return sv;
                                }
                            }
                        }
                    } catch (java.lang.Throwable ignored) {
                    }
                }
                /* 再兜底：getBuddyInfo / getContact，从返回对象里取 uin */
                for (String mn : new String[]{"getBuddyInfo", "getContact", "getContactInfo"}) {
                    try {
                        for (java.lang.reflect.Method m : objQrouteApi.getClass().getMethods()) {
                            if (!m.getName().equals(mn)) continue;
                            Class<?>[] ps = m.getParameterTypes();
                            if (ps.length != 1 || ps[0] != String.class) continue;
                            m.setAccessible(true);
                            Object r = m.invoke(objQrouteApi, str);
                            if (r == null) continue;
                            for (String fld : new String[]{"uin", "peerUin", "Uin"}) {
                                Object v = fieldValue(r, fld);
                                if (v != null) {
                                    String sv = String.valueOf(v);
                                    if (sv.matches("\\d+") && !"0".equals(sv)) {
                                        return sv;
                                    }
                                }
                            }
                        }
                    } catch (java.lang.Throwable ignored) {
                    }
                }
                return "";
            } catch (java.lang.Throwable unused2) {
            }
        }
        return "";
    }

    private static java.lang.Object invokeNoArgs(java.lang.Object obj, java.lang.String str) {
        try {
            java.lang.reflect.Method method = obj.getClass().getMethod(str, new java.lang.Class[0]);
            method.setAccessible(true);
            return method.invoke(obj, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused) {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
                try {
                    java.lang.reflect.Method declaredMethod = superclass.getDeclaredMethod(str, new java.lang.Class[0]);
                    declaredMethod.setAccessible(true);
                    return declaredMethod.invoke(obj, new java.lang.Object[0]);
                } catch (java.lang.Throwable unused2) {
                }
            }
            return null;
        }
    }

    private static java.lang.String jsonEsc(java.lang.String str) {
        if (str == null) {
            return "";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder(str.length() + 8);
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt == '\t') {
                sb.append("\\t");
            } else if (cCharAt == '\n') {
                sb.append("\\n");
            } else if (cCharAt == '\r') {
                sb.append("\\r");
            } else if (cCharAt == '\"') {
                sb.append("\\\"");
            } else if (cCharAt == '\\') {
                sb.append("\\\\");
            } else if (cCharAt < ' ') {
                sb.append(java.lang.String.format("\\u%04x", java.lang.Integer.valueOf(cCharAt)));
            } else {
                sb.append(cCharAt);
            }
        }
        return sb.toString();
    }

    public static java.lang.String selfInfoJson() {
        java.lang.String strValueOf;
        java.lang.String strValueOf2;
        java.lang.String strValueOf3;
        try {
            java.lang.Class<?> cls = cls("mqq.app.MobileQQ");
            java.lang.Object objInvoke = cls.getMethod("getMobileQQ", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
            if (objInvoke == null) {
                return "{}";
            }
            java.lang.Object objInvoke2 = cls.getMethod("waitAppRuntime", new java.lang.Class[0]).invoke(objInvoke, new java.lang.Object[0]);
            java.lang.String strReplaceAll = "";
            if (objInvoke2 != null) {
                java.lang.Object objInvokeNoArgs = invokeNoArgs(objInvoke2, "getCurrentUin");
                strValueOf2 = objInvokeNoArgs != null ? java.lang.String.valueOf(objInvokeNoArgs) : "";
                java.lang.Object objInvokeNoArgs2 = invokeNoArgs(objInvoke2, "getCurrentUid");
                strValueOf3 = objInvokeNoArgs2 != null ? java.lang.String.valueOf(objInvokeNoArgs2) : "";
                java.lang.Object objInvokeNoArgs3 = invokeNoArgs(objInvoke2, "getCurrentNick");
                strValueOf = objInvokeNoArgs3 != null ? java.lang.String.valueOf(objInvokeNoArgs3) : "";
            } else {
                strValueOf = "";
                strValueOf2 = strValueOf;
                strValueOf3 = strValueOf2;
            }
            if (strValueOf2 != null) {
                strReplaceAll = strValueOf2.replaceAll("[^0-9]", "");
            }
            return "{\"uid\":\"" + jsonEsc(strValueOf3) + "\",\"uin\":" + (strReplaceAll.isEmpty() ? 0L : java.lang.Long.parseLong(strReplaceAll)) + ",\"nick\":\"" + jsonEsc(strValueOf) + "\"}";
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("获取自身信息失败: " + th);
            return "{}";
        }
    }

    public static com.tencent.qqlitepro.http.QqKernel.SendResult recallMsg(java.lang.String str, long j, long j2) {
        com.tencent.qqlitepro.http.QqKernel.SendResult sendResult = new com.tencent.qqlitepro.http.QqKernel.SendResult();
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            if (methodFindMethod == null) {
                sendResult.msg = "KernelServiceUtil.g()(IQQNTWrapperSession) 未找到";
                return sendResult;
            }
            java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
            if (objInvoke == null) {
                sendResult.msg = "IQQNTWrapperSession 为 null";
                return sendResult;
            }
            java.lang.reflect.Method methodFindMethod2 = findMethod(objInvoke.getClass(), "getMsgService", new java.lang.Class[0]);
            if (methodFindMethod2 == null) {
                sendResult.msg = "IQQNTWrapperSession.getMsgService() 未找到";
                return sendResult;
            }
            java.lang.Object objInvoke2 = methodFindMethod2.invoke(objInvoke, new java.lang.Object[0]);
            if (objInvoke2 == null) {
                sendResult.msg = "IKernelMsgService 为 null";
                return sendResult;
            }
            java.lang.Object objCreateContact = createContact((str == null || !str.matches("\\d+")) ? 1 : 2, str);
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls2.getClassLoader(), new java.lang.Class[]{cls2}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda10(iArr, strArr, countDownLatch));
            java.util.ArrayList arrayList = new java.util.ArrayList();
            arrayList.add(java.lang.Long.valueOf(j));
            java.lang.reflect.Method methodFindMethod3 = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelMsgService"), "recallMsg", cls, java.util.ArrayList.class, cls2);
            if (methodFindMethod3 == null) {
                methodFindMethod3 = findMethod(objInvoke2.getClass(), "recallMsg", cls, java.util.ArrayList.class, cls2);
            }
            if (methodFindMethod3 == null) {
                sendResult.msg = "IKernelMsgService.recallMsg(Contact,ArrayList<Long>,IOperateCallback) 未找到";
                return sendResult;
            }
            methodFindMethod3.invoke(objInvoke2, objCreateContact, arrayList, objNewProxyInstance);
            if (!countDownLatch.await(j2, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                sendResult.timeout = true;
                sendResult.msg = "等待 recallMsg 回调超时";
            } else {
                sendResult.code = iArr[0];
                sendResult.msg = strArr[0];
            }
            return sendResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("撤回消息反射失败: " + th);
            sendResult.msg = java.lang.String.valueOf(th);
            return sendResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$recallMsg$2(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    /**
     * 宿主 Application / 运行时是否已经就绪。
     *
     * ===== 为什么必须挡在调用之前 =====
     *
     * 崩溃链（真机 qqmax_20261212.log 实录）：
     *
     *   QqKernel.kernelGroupService()
     *     → KernelServiceUtil.g()
     *       → KernelServiceProviderInjector.a()
     *         → MobileQQ.waitAppRuntime()
     *           → MobileQQ.doInit()
     *             → new MainService()
     *               → MsfServiceSdk.get()
     *                 → MsfService.<clinit>
     *                   → MsfCore.<clinit>
     *                     → ApplicationDelegate.getFilesDir()  ← null
     *
     * 也就是说，Application 还没 attach 时调内核，
     * 会把宿主**本应在正常时机完成的初始化**提前拽起来，
     * 结果 MsfCore 静态初始化时拿到 null 的 ApplicationDelegate。
     *
     * 而且 <clinit> 抛的是 ExceptionInInitializerError：
     * JVM 会把这个类标记为初始化失败，**整个进程生命周期内**
     * 再访问 MsfCore 都会直接抛 NoClassDefFoundError ——
     * 一次抢跑就把宿主的网络/MSF 永久打坏。
     *
     * 所以不能靠 catch（catch 到也已经污染了），
     * 必须在调用**之前**判断：
     *   · MobileQQ.sMobileQQ 非空（Application 已 attach）
     *   · peekAppRuntime() 非空（运行时已建好，此时不会再走 doInit）
     *
     * 两者都满足才放行，否则返回 false，调用方静默跳过。
     */
    private static boolean hostAppReady() {
        try {
            Class<?> mq = cls("mqq.app.MobileQQ");
            if (mq == null) {
                return false;
            }
            Object inst = null;
            try {
                inst = mq.getField("sMobileQQ").get(null);
            } catch (Throwable ignored) {
            }
            if (inst == null) {
                /* Application 还没 attach：任何内核调用都会被拒 */
                return false;
            }
            Object rt = mq.getMethod("peekAppRuntime").invoke(inst);
            /*
             * peekAppRuntime 非空 = 运行时已建好。
             * 注意不能用 waitAppRuntime：它正是会把 doInit 拽起来的那条路。
             */
            return rt != null;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static java.lang.Object kernelGroupService() throws java.lang.Throwable {
        /*
         * 抢跑守卫：Application 未就绪时直接抛出，由调用方的
         * catch 当普通失败处理（不触发宿主 MsfCore 静态初始化）。
         */
        if (!hostAppReady()) {
            throw new java.lang.IllegalStateException("宿主运行时未就绪");
        }
        java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
        if (methodFindMethod == null) {
            throw new java.lang.NoSuchMethodException("KernelServiceUtil.g()(IQQNTWrapperSession) not found");
        }
        java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
        if (objInvoke == null) {
            return null;
        }
        java.lang.reflect.Method methodFindMethod2 = findMethod(objInvoke.getClass(), "getGroupService", new java.lang.Class[0]);
        if (methodFindMethod2 == null) {
            throw new java.lang.NoSuchMethodException("IQQNTWrapperSession.getGroupService() not found");
        }
        return methodFindMethod2.invoke(objInvoke, new java.lang.Object[0]);
    }

    /**
     * 取群完整信息（宿主内核能力）。
     */
    public static java.lang.Object getGroupAllInfoEx(long groupCode, long timeoutMs) {
        try {
            java.lang.Object svc = kernelGroupService();
            if (svc == null) {
                com.tencent.qqlitepro.util.Log.w("群信息: kernelGroupService 不可用");
                return null;
            }
            Class<?> srcCls = cls("com.tencent.qqnt.kernel.nativeinterface.GroupInfoSource");
            Object src = null;
            try {
                src = java.lang.Enum.valueOf(
                        srcCls.asSubclass(java.lang.Enum.class), "KUNSPECIFIED");
            } catch (Throwable ignored) {
            }
            java.lang.reflect.Method m = findMethod(svc.getClass(), "getGroupAllInfo",
                    java.lang.Long.TYPE, srcCls,
                    cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
            if (m == null) {
                return null;
            }
            m.setAccessible(true);
            final java.lang.Object[] result = new java.lang.Object[1];
            final java.util.concurrent.CountDownLatch latch =
                    new java.util.concurrent.CountDownLatch(1);
            Class<?> cbCls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object p, java.lang.reflect.Method mm,
                                             Object[] args) {
                            try {
                                if (args != null) {
                                    for (Object a : args) {
                                        if (a != null && a.getClass().getName()
                                                .endsWith("GroupAllInfo")) {
                                            result[0] = a;
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            latch.countDown();
                            return null;
                        }
                    });
            m.invoke(svc, java.lang.Long.valueOf(groupCode), src, cb);
            latch.await(Math.max(1000L, timeoutMs),
                    java.util.concurrent.TimeUnit.MILLISECONDS);
            return result[0];
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("群信息: getGroupAllInfo 失败 " + t);
            return null;
        }
    }

    /** 群信息监听缓存（onGroupAllInfoChange 异步回填） */
    private static final java.util.Map<java.lang.Long, Object> sGroupInfoCache =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Object sGroupListenerProxy = null;
    private static volatile long sGroupListenerId = 0L;

    /** 确保群监听已注册（幂等） */
    private static synchronized void ensureGroupListener() {
        if (sGroupListenerProxy != null) {
            return;
        }
        try {
            Object svc = kernelGroupService();
            if (svc == null) {
                return;
            }
            Class<?> listenerCls = cls(
                    "com.tencent.qqnt.kernel.nativeinterface.IKernelGroupListener");
            Object proxy = java.lang.reflect.Proxy.newProxyInstance(
                    listenerCls.getClassLoader(), new Class<?>[]{listenerCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object p, java.lang.reflect.Method m,
                                             Object[] args) {
                            try {
                                String mn = m.getName();
                                if ("onGroupAllInfoChange".equals(mn)
                                        && args != null && args.length >= 1
                                        && args[0] != null) {
                                    Object info = args[0];
                                    long code = longOf(fieldValue(info, "groupCode"));
                                    if (code > 0) {
                                        sGroupInfoCache.put(java.lang.Long.valueOf(code), info);
                                        com.tencent.qqlitepro.util.Log.i(
                                                "群信息: 监听收到 group=" + code);
                                    }
                                } else if ("onGroupDetailInfoChange".equals(mn)
                                        && args != null && args.length >= 1
                                        && args[0] != null) {
                                    Object info = args[0];
                                    long code = longOf(fieldValue(info, "groupCode"));
                                    if (code > 0 && !sGroupInfoCache.containsKey(
                                            java.lang.Long.valueOf(code))) {
                                        sGroupInfoCache.put(java.lang.Long.valueOf(code), info);
                                    }
                                }
                            } catch (Throwable ignored) {
                            }
                            Class<?> rt = m.getReturnType();
                            if (rt == void.class) return null;
                            if (rt == boolean.class) return Boolean.FALSE;
                            if (rt == int.class) return Integer.valueOf(0);
                            if (rt == long.class) return java.lang.Long.valueOf(0L);
                            return null;
                        }
                    });
            java.lang.reflect.Method add = findMethod(svc.getClass(),
                    "addKernelGroupListener", listenerCls);
            if (add == null) {
                return;
            }
            add.setAccessible(true);
            Object ret = add.invoke(svc, proxy);
            sGroupListenerProxy = proxy;
            sGroupListenerId = longOf(ret);
            com.tencent.qqlitepro.util.Log.i("群信息: 群监听已注册 id=" + sGroupListenerId);
        } catch (Throwable ignored) {
        }
    }

    /** 触发请求并轮询监听缓存 */
    private static Object requestAndWaitGroupInfo(long groupCode, long timeoutMs) {
        try {
            String[] sources = new String[]{"KAIO", "KRECENTCONTACT", "KUNSPECIFIED"};
            long deadline = System.currentTimeMillis() + Math.max(2500L, timeoutMs);
            for (String srcName : sources) {
                fireGroupInfoRequest("getGroupAllInfo", groupCode, srcName);
                long until = Math.min(deadline, System.currentTimeMillis() + 1200L);
                while (System.currentTimeMillis() < until) {
                    Object c = sGroupInfoCache.get(java.lang.Long.valueOf(groupCode));
                    if (c != null) {
                        return c;
                    }
                    try {
                        Thread.sleep(120L);
                    } catch (Throwable ignored) {
                        break;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void fireGroupInfoRequest(String methodName, long groupCode,
                                             String srcName) {
        try {
            Object svc = kernelGroupService();
            if (svc == null) {
                return;
            }
            Class<?> srcCls = cls("com.tencent.qqnt.kernel.nativeinterface.GroupInfoSource");
            Object src = null;
            try {
                src = java.lang.Enum.valueOf(srcCls.asSubclass(java.lang.Enum.class), srcName);
            } catch (Throwable ignored) {
            }
            java.lang.reflect.Method m = findMethod(svc.getClass(), methodName,
                    java.lang.Long.TYPE, srcCls,
                    cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
            if (m == null) {
                return;
            }
            m.setAccessible(true);
            Class<?> cbCls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object p, java.lang.reflect.Method mm,
                                             Object[] args) {
                            return null;
                        }
                    });
            m.invoke(svc, java.lang.Long.valueOf(groupCode), src, cb);
        } catch (Throwable ignored) {
        }
    }

    /** 鲁棒获取群信息 */
    public static java.lang.Object getGroupInfoRobust(long groupCode, long timeoutMs) {
        try {
            Object cached = sGroupInfoCache.get(java.lang.Long.valueOf(groupCode));
            if (cached != null) {
                return cached;
            }
        } catch (Throwable ignored) {
        }
        ensureGroupListener();
        Object hit = requestAndWaitGroupInfo(groupCode, timeoutMs);
        if (hit != null) {
            return hit;
        }
        return getGroupAllInfoEx(groupCode, timeoutMs);
    }

    /** 把 GroupAllInfo 关键字段转成中文映射（测试/展示用） */
    public static java.util.LinkedHashMap<java.lang.String, java.lang.String>
            describeGroupAllInfo(java.lang.Object info) {
        java.util.LinkedHashMap<java.lang.String, java.lang.String> out =
                new java.util.LinkedHashMap<>();
        if (info == null) {
            return out;
        }
        String[][] fields = new String[][]{
                {"groupCode", "群号"},
                {"groupName", "群名"},
                {"remarkName", "我的群备注"},
                {"fingerMemo", "群简介"},
                {"memberNum", "成员数"},
                {"maxMemberNum", "成员上限"},
                {"ownerUid", "群主uid"},
                {"isTop", "是否置顶"},
                {"cmdUinPrivilege", "我的身份"},
                {"cmdUinJoinTime", "我的入群时间"},
                {"shutUpAllTimestamp", "全员禁言时间戳"},
                {"groupSecLevel", "群安全等级"},
                {"certType", "认证类型"},
                {"joinGroupAuth", "加群验证方式"}
        };
        for (String[] f : fields) {
            try {
                Object v = fieldValue(info, f[0]);
                if (v != null) {
                    out.put(f[1] + "(" + f[0] + ")", java.lang.String.valueOf(v));
                }
            } catch (Throwable ignored) {
            }
        }
        return out;
    }

    private static java.lang.String rawDetailString(java.lang.Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            java.lang.reflect.Method method = obj.getClass().getMethod("toJson", new java.lang.Class[0]);
            method.setAccessible(true);
            java.lang.Object objInvoke = method.invoke(obj, new java.lang.Object[0]);
            if (objInvoke != null) {
                return java.lang.String.valueOf(objInvoke);
            }
        } catch (java.lang.Throwable unused) {
        }
        java.lang.Object objFieldValue = fieldValue(obj, "groupCode");
        java.lang.Object objFieldValue2 = fieldValue(obj, "shutUpAllTimestamp");
        return "{\"groupCode\":" + (objFieldValue instanceof java.lang.Number ? ((java.lang.Number) objFieldValue).longValue() : 0L) + ",\"shutUpAllTimestamp\":" + (objFieldValue2 instanceof java.lang.Number ? ((java.lang.Number) objFieldValue2).longValue() : 0L) + "}";
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult banAllStatus(java.lang.String str) {
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objGroupDetail = groupDetail(str);
            java.lang.Object objFieldValue = fieldValue(objGroupDetail, "shutUpAllTimestamp");
            banResult.shutUpAllTimestamp = objFieldValue instanceof java.lang.Number ? ((java.lang.Number) objFieldValue).longValue() : 0L;
            int i = 1;
            banResult.muted = banResult.shutUpAllTimestamp != 0;
            banResult.groupCode = java.lang.String.valueOf(groupCodeOf(str));
            banResult.rawJson = rawDetailString(objGroupDetail);
            if (objGroupDetail != null) {
                i = 0;
            }
            banResult.code = i;
            banResult.msg = banResult.muted ? "当前群已开启全员禁言" : "当前群未全员禁言";
            if (objGroupDetail == null) {
                banResult.msg = "暂未获取到该群详情缓存（可先进入该群聊天触发加载）";
            }
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("查询全员禁言状态失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult setGroupShutUp(java.lang.String str, boolean z, long j) {
        java.lang.String str2 = "";
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                banResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                return banResult;
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                banResult.msg = "无法解析群号 groupCode（groupId 不是数字且无群详情）";
                return banResult;
            }
            banResult.groupCode = java.lang.String.valueOf(jGroupCodeOf);
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda31(iArr, strArr, countDownLatch));
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "setGroupShutUp", java.lang.Long.TYPE, java.lang.Boolean.TYPE, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "setGroupShutUp", java.lang.Long.TYPE, java.lang.Boolean.TYPE, cls);
            }
            if (methodFindMethod == null) {
                banResult.msg = "setGroupShutUp(long,boolean,IOperateCallback) 未找到";
                return banResult;
            }
            methodFindMethod.invoke(objKernelGroupService, java.lang.Long.valueOf(jGroupCodeOf), java.lang.Boolean.valueOf(z), objNewProxyInstance);
            if (!countDownLatch.await(j, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                banResult.timeout = true;
                banResult.msg = "等待 setGroupShutUp 回调超时";
            } else {
                banResult.code = iArr[0];
                banResult.msg = strArr[0];
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder("{\"result\":");
            sb.append(iArr[0]);
            sb.append(",\"errMsg\":\"");
            java.lang.String str3 = strArr[0];
            if (str3 != null) {
                str2 = str3;
            }
            sb.append(str2);
            sb.append("\"}");
            banResult.rawJson = sb.toString();
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("setGroupShutUp 反射失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$setGroupShutUp$3(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult modifyGroupName(java.lang.String str, java.lang.String str2, boolean z, long j) {
        java.lang.String str3 = "";
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                banResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                return banResult;
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                banResult.msg = "无法解析群号 groupCode（groupId 不是数字且无群详情）";
                return banResult;
            }
            banResult.groupCode = java.lang.String.valueOf(jGroupCodeOf);
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda32(iArr, strArr, countDownLatch));
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "modifyGroupName", java.lang.Long.TYPE, java.lang.String.class, java.lang.Boolean.TYPE, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "modifyGroupName", java.lang.Long.TYPE, java.lang.String.class, java.lang.Boolean.TYPE, cls);
            }
            if (methodFindMethod == null) {
                banResult.msg = "modifyGroupName(long,String,boolean,IOperateCallback) 未找到";
                return banResult;
            }
            methodFindMethod.invoke(objKernelGroupService, java.lang.Long.valueOf(jGroupCodeOf), str2, java.lang.Boolean.valueOf(z), objNewProxyInstance);
            if (!countDownLatch.await(j, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                banResult.timeout = true;
                banResult.msg = "等待 modifyGroupName 回调超时";
            } else {
                banResult.code = iArr[0];
                banResult.msg = strArr[0];
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder("{\"result\":");
            sb.append(iArr[0]);
            sb.append(",\"errMsg\":\"");
            java.lang.String str4 = strArr[0];
            if (str4 != null) {
                str3 = str4;
            }
            sb.append(str3);
            sb.append("\"}");
            banResult.rawJson = sb.toString();
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("modifyGroupName 反射失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$modifyGroupName$4(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    private static java.lang.String uinToUid(java.lang.String str) {
        java.lang.Object obj;
        if (str != null && !str.isEmpty()) {
            try {
                java.lang.Object objQrouteApi = qrouteApi("com.tencent.qqnt.watch.contact.api.IContactRuntimeService");
                if (objQrouteApi == null) {
                    return "";
                }
                java.lang.String[] strArr = {"uin2UidMap", "uinUidMap", "uinToUidMap", "uidMap"};
                for (int i = 0; i < 4; i++) {
                    try {
                        java.lang.Object objFieldValue = fieldValue(objQrouteApi, strArr[i]);
                        if ((objFieldValue instanceof java.util.Map) && (obj = ((java.util.Map) objFieldValue).get(str)) != null && !java.lang.String.valueOf(obj).isEmpty()) {
                            return java.lang.String.valueOf(obj);
                        }
                    } catch (java.lang.Throwable unused) {
                    }
                }
            } catch (java.lang.Throwable th) {
                com.tencent.qqlitepro.util.Log.w("uin→uid 换算失败: " + th);
            }
        }
        return "";
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult kickMember(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                banResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                return banResult;
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                banResult.msg = "无法解析群号 groupCode（groupId 不是数字且无群详情）";
                return banResult;
            }
            banResult.groupCode = java.lang.String.valueOf(jGroupCodeOf);
            java.lang.String str4 = "";
            java.lang.String strTrim = (str2 == null || str2.trim().isEmpty()) ? "" : str2.trim();
            if (strTrim.matches("\\d+")) {
                strTrim = uinToUid(strTrim);
                if (strTrim.isEmpty()) {
                    banResult.msg = "纯数字 uin 无法换算为 uid（该成员可能不是好友/未在缓存中），请传 u_ 开头的 uid";
                    banResult.code = -6;
                    return banResult;
                }
            }
            if (!strTrim.startsWith("u_")) {
                banResult.msg = "memberUidOrUin 无法识别（需 u_ 开头 uid 或纯数字 uin）";
                banResult.code = -6;
                return banResult;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKickMemberOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda6(iArr, strArr, countDownLatch));
            java.util.ArrayList arrayList = new java.util.ArrayList();
            arrayList.add(strTrim);
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "kickMember", java.lang.Long.TYPE, java.util.ArrayList.class, java.lang.Boolean.TYPE, java.lang.String.class, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "kickMember", java.lang.Long.TYPE, java.util.ArrayList.class, java.lang.Boolean.TYPE, java.lang.String.class, cls);
            }
            if (methodFindMethod == null) {
                banResult.msg = "kickMember(long,ArrayList<String>,boolean,String,IKickMemberOperateCallback) 未找到";
                return banResult;
            }
            java.lang.Object[] objArr = new java.lang.Object[5];
            objArr[0] = java.lang.Long.valueOf(jGroupCodeOf);
            objArr[1] = arrayList;
            objArr[2] = false;
            if (str3 != null) {
                str4 = str3;
            }
            objArr[3] = str4;
            objArr[4] = objNewProxyInstance;
            methodFindMethod.invoke(objKernelGroupService, objArr);
            if (!countDownLatch.await(8000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                banResult.timeout = true;
                banResult.msg = "等待 kickMember 回调超时";
            } else {
                banResult.code = iArr[0];
                banResult.msg = strArr[0];
            }
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("kickMember 反射失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$kickMember$5(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult modifyGroupRemark(java.lang.String str, java.lang.String str2) {
        java.lang.String str3 = "";
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                banResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                return banResult;
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                banResult.msg = "无法解析群号 groupCode（groupId 不是数字且无群详情）";
                return banResult;
            }
            banResult.groupCode = java.lang.String.valueOf(jGroupCodeOf);
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda30(iArr, strArr, countDownLatch));
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "modifyGroupRemark", java.lang.Long.TYPE, java.lang.String.class, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "modifyGroupRemark", java.lang.Long.TYPE, java.lang.String.class, cls);
            }
            if (methodFindMethod == null) {
                banResult.msg = "modifyGroupRemark(long,String,IOperateCallback) 未找到";
                return banResult;
            }
            java.lang.Object[] objArr = new java.lang.Object[3];
            objArr[0] = java.lang.Long.valueOf(jGroupCodeOf);
            if (str2 != null) {
                str3 = str2;
            }
            objArr[1] = str3;
            objArr[2] = objNewProxyInstance;
            methodFindMethod.invoke(objKernelGroupService, objArr);
            if (!countDownLatch.await(8000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                banResult.timeout = true;
                banResult.msg = "等待 modifyGroupRemark 回调超时";
            } else {
                banResult.code = iArr[0];
                banResult.msg = strArr[0];
            }
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("modifyGroupRemark 反射失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$modifyGroupRemark$6(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    public static java.lang.String getGroupMembers(java.lang.String str) {
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                return "[]";
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                return "[]";
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IGroupMemberListCallback");
            java.lang.Object[] objArr = new java.lang.Object[1];
            java.lang.String str2 = "isRobot";
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.String str3 = "lastSpeakTime";
            java.lang.String str4 = "joinTime";
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda23(objArr, countDownLatch));
            java.lang.String str5 = "shutUpTime";
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "getAllMemberList", java.lang.Long.TYPE, java.lang.Boolean.TYPE, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "getAllMemberList", java.lang.Long.TYPE, java.lang.Boolean.TYPE, cls);
            }
            if (methodFindMethod == null) {
                return "[]";
            }
            methodFindMethod.invoke(objKernelGroupService, java.lang.Long.valueOf(jGroupCodeOf), false, objNewProxyInstance);
            if (!countDownLatch.await(6000L, java.util.concurrent.TimeUnit.MILLISECONDS) || objArr[0] == null) {
                java.lang.Object[] objArr2 = new java.lang.Object[1];
                java.util.concurrent.CountDownLatch countDownLatch2 = new java.util.concurrent.CountDownLatch(1);
                methodFindMethod.invoke(objKernelGroupService, java.lang.Long.valueOf(jGroupCodeOf), true, java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda24(objArr2, countDownLatch2)));
                if (!countDownLatch2.await(8000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    return "[]";
                }
                objArr[0] = objArr2[0];
            }
            java.lang.Object objFieldValue = fieldValue(objArr[0], "infos");
            if (!(objFieldValue instanceof java.util.Map)) {
                return "[]";
            }
            com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
            for (java.lang.Object obj : ((java.util.Map) objFieldValue).values()) {
                if (obj != null) {
                    com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
                    java.lang.Object objFieldValue2 = fieldValue(obj, "uid");
                    java.lang.String strValueOf = "";
                    jsonObject.addProperty("uid", objFieldValue2 == null ? "" : java.lang.String.valueOf(objFieldValue2));
                    java.lang.Object objFieldValue3 = fieldValue(obj, "uin");
                    jsonObject.addProperty("uin", java.lang.Long.valueOf(objFieldValue3 instanceof java.lang.Number ? ((java.lang.Number) objFieldValue3).longValue() : 0L));
                    java.lang.Object objFieldValue4 = fieldValue(obj, "nick");
                    jsonObject.addProperty("nick", objFieldValue4 == null ? "" : java.lang.String.valueOf(objFieldValue4));
                    java.lang.Object objFieldValue5 = fieldValue(obj, "cardName");
                    if (objFieldValue5 != null) {
                        strValueOf = java.lang.String.valueOf(objFieldValue5);
                    }
                    jsonObject.addProperty("cardName", strValueOf);
                    jsonObject.addProperty("role", memberRoleName(fieldValue(obj, "role")));
                    java.lang.String str6 = str5;
                    java.lang.Object objFieldValue6 = fieldValue(obj, str6);
                    jsonObject.addProperty(str6, java.lang.Long.valueOf(objFieldValue6 instanceof java.lang.Number ? ((java.lang.Number) objFieldValue6).longValue() : 0L));
                    java.lang.String str7 = str4;
                    java.lang.Object objFieldValue7 = fieldValue(obj, str7);
                    jsonObject.addProperty(str7, java.lang.Long.valueOf(objFieldValue7 instanceof java.lang.Number ? ((java.lang.Number) objFieldValue7).longValue() : 0L));
                    java.lang.String str8 = str3;
                    java.lang.Object objFieldValue8 = fieldValue(obj, str8);
                    jsonObject.addProperty(str8, java.lang.Long.valueOf(objFieldValue8 instanceof java.lang.Number ? ((java.lang.Number) objFieldValue8).longValue() : 0L));
                    java.lang.String str9 = str2;
                    java.lang.Object objFieldValue9 = fieldValue(obj, str9);
                    jsonObject.addProperty(str9, java.lang.Boolean.valueOf((objFieldValue9 instanceof java.lang.Boolean) && ((java.lang.Boolean) objFieldValue9).booleanValue()));
                    jsonArray.add(jsonObject);
                    str5 = str6;
                    str4 = str7;
                    str3 = str8;
                    str2 = str9;
                }
            }
            return jsonArray.toString();
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("获取群成员列表失败: " + th);
            return "[]";
        }
    }

    static /* synthetic */ java.lang.Object lambda$getGroupMembers$7(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    static /* synthetic */ java.lang.Object lambda$getGroupMembers$8(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    public static com.tencent.qqlitepro.http.QqKernel.BanResult quitGroup(java.lang.String str) {
        com.tencent.qqlitepro.http.QqKernel.BanResult banResult = new com.tencent.qqlitepro.http.QqKernel.BanResult();
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                banResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                return banResult;
            }
            long jGroupCodeOf = groupCodeOf(str);
            if (jGroupCodeOf == 0) {
                banResult.msg = "无法解析群号 groupCode（groupId 不是数字且无群详情）";
                return banResult;
            }
            banResult.groupCode = java.lang.String.valueOf(jGroupCodeOf);
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda27(iArr, strArr, countDownLatch));
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupService"), "quitGroup", java.lang.Long.TYPE, cls);
            if (methodFindMethod == null) {
                methodFindMethod = findMethod(objKernelGroupService.getClass(), "quitGroup", java.lang.Long.TYPE, cls);
            }
            if (methodFindMethod == null) {
                banResult.msg = "quitGroup(long,IOperateCallback) 未找到";
                return banResult;
            }
            methodFindMethod.invoke(objKernelGroupService, java.lang.Long.valueOf(jGroupCodeOf), objNewProxyInstance);
            if (!countDownLatch.await(8000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                banResult.timeout = true;
                banResult.msg = "等待 quitGroup 回调超时";
            } else {
                banResult.code = iArr[0];
                banResult.msg = strArr[0];
            }
            return banResult;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("quitGroup 反射失败: " + th);
            banResult.msg = java.lang.String.valueOf(th);
            return banResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$quitGroup$9(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        int iLongValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj3 = objArr[0];
        if (obj3 != null) {
            if (obj3 instanceof java.lang.Integer) {
                iLongValue = ((java.lang.Integer) obj3).intValue();
            } else {
                iLongValue = obj3 instanceof java.lang.Number ? (int) ((java.lang.Number) obj3).longValue() : -1;
            }
            iArr[0] = iLongValue;
        }
        if (objArr.length > 1 && (obj2 = objArr[1]) != null) {
            strArr[0] = java.lang.String.valueOf(obj2);
        }
        countDownLatch.countDown();
        return null;
    }

    private static long epochSec(java.lang.Object obj) {
        if (obj == null) {
            return 0L;
        }
        if (obj instanceof java.lang.Number) {
            long jLongValue = ((java.lang.Number) obj).longValue();
            return java.lang.Math.abs(jLongValue) > 1000000000000L ? jLongValue / 1000 : jLongValue;
        }
        java.lang.String strTrim = java.lang.String.valueOf(obj).trim();
        if (strTrim.isEmpty()) {
            return 0L;
        }
        if (strTrim.charAt(0) == '+' || strTrim.charAt(0) == '-' || java.lang.Character.isDigit(strTrim.charAt(0))) {
            int i = 0;
            while (true) {
                if (i < strTrim.length()) {
                    char cCharAt = strTrim.charAt(i);
                    if (!java.lang.Character.isDigit(cCharAt) && cCharAt != '+' && cCharAt != '-' && cCharAt != '.') {
                        break;
                    }
                    i++;
                } else {
                    try {
                        long j = (long) java.lang.Double.parseDouble(strTrim);
                        return java.lang.Math.abs(j) > 1000000000000L ? j / 1000 : j;
                    } catch (java.lang.Throwable unused) {
                    }
                }
            }
        }
        java.lang.String[] strArr = {"yyyy-MM-dd HH:mm:ss", "yyyy-MM-dd HH:mm", "yyyy-MM-dd", "yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm", "yyyy/MM/dd"};
        java.text.ParsePosition parsePosition = new java.text.ParsePosition(0);
        for (int i2 = 0; i2 < 6; i2++) {
            try {
                java.text.SimpleDateFormat simpleDateFormat = new java.text.SimpleDateFormat(strArr[i2], java.util.Locale.US);
                simpleDateFormat.setLenient(false);
                simpleDateFormat.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Shanghai"));
                parsePosition.setIndex(0);
                parsePosition.setErrorIndex(-1);
                java.util.Date date = simpleDateFormat.parse(strTrim, parsePosition);
                if (date != null && parsePosition.getIndex() == strTrim.length()) {
                    return date.getTime() / 1000;
                }
            } catch (java.lang.Throwable unused2) {
            }
        }
        try {
            return java.time.OffsetDateTime.parse(strTrim).toEpochSecond();
        } catch (java.lang.Throwable unused3) {
            try {
                return java.time.LocalDateTime.parse(strTrim.replace(' ', 'T')).atZone(java.time.ZoneId.of("Asia/Shanghai")).toEpochSecond();
            } catch (java.lang.Throwable unused4) {
                return 0L;
            }
        }
    }

    private static long feedTimeOr(com.google.gson.JsonObject jsonObject, java.lang.String... strArr) {
        if (jsonObject == null) {
            return 0L;
        }
        for (java.lang.String str : strArr) {
            com.google.gson.JsonElement jsonElement = jsonObject.get(str);
            if (jsonElement != null && !jsonElement.isJsonNull() && jsonElement.isJsonPrimitive()) {
                com.google.gson.JsonPrimitive asJsonPrimitive = jsonElement.getAsJsonPrimitive();
                long jEpochSec = epochSec(asJsonPrimitive.isNumber() ? java.lang.Long.valueOf(asJsonPrimitive.getAsLong()) : asJsonPrimitive.getAsString());
                if (jEpochSec > 0) {
                    return jEpochSec;
                }
            }
        }
        return 0L;
    }

    public static long longOf(java.lang.Object obj) {
        if (obj instanceof java.lang.Number) {
            return ((java.lang.Number) obj).longValue();
        }
        if (obj == null) {
            return 0L;
        }
        try {
            return java.lang.Long.parseLong(java.lang.String.valueOf(obj).trim());
        } catch (java.lang.Throwable unused) {
            return 0L;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int intOf(java.lang.Object obj) {
        if (obj instanceof java.lang.Number) {
            return ((java.lang.Number) obj).intValue();
        }
        if (obj == null) {
            return 0;
        }
        try {
            return java.lang.Integer.parseInt(java.lang.String.valueOf(obj).trim());
        } catch (java.lang.Throwable unused) {
            return 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String strOf(java.lang.Object obj) {
        return obj == null ? "" : java.lang.String.valueOf(obj);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String chain(java.lang.Throwable th) {
        if (th == null) {
            return "null";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder(java.lang.String.valueOf(th));
        java.lang.Throwable cause = th.getCause();
        for (int i = 0; cause != null && cause != th && i < 6; i++) {
            sb.append(" <- ");
            sb.append(cause);
            cause = cause.getCause();
        }
        return sb.toString();
    }

    private static java.lang.Object kernelGroupApiService() throws java.lang.Throwable {
        java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "b", new java.lang.Class[0]);
        if (methodFindMethod == null) {
            throw new java.lang.NoSuchMethodException("KernelServiceUtil.b() not found");
        }
        methodFindMethod.setAccessible(true);
        try {
            java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
            java.lang.StringBuilder sb = new java.lang.StringBuilder("群公告: KernelServiceUtil.b()=");
            sb.append(objInvoke == null ? "null" : objInvoke.getClass().getName());
            com.tencent.qqlitepro.util.Log.i(sb.toString());
            return objInvoke;
        } catch (java.lang.reflect.InvocationTargetException e) {
            throw new java.lang.RuntimeException("KernelServiceUtil.b() 抛异常: " + chain(e.getCause()), e);
        }
    }

    private static java.lang.Object nativeGroupService(java.lang.Object obj) {
        if (obj == null) {
            return null;
        }
        for (java.lang.reflect.Method method : obj.getClass().getMethods()) {
            if ("getService".equals(method.getName()) && com.tencent.qqlitepro.util.Log$$ExternalSyntheticBackport0.m(method) == 0) {
                try {
                    method.setAccessible(true);
                    java.lang.Object objInvoke = method.invoke(obj, new java.lang.Object[0]);
                    java.lang.StringBuilder sb = new java.lang.StringBuilder();
                    sb.append("群公告: 原生群服务=");
                    sb.append(objInvoke == null ? "null" : objInvoke.getClass().getName());
                    com.tencent.qqlitepro.util.Log.i(sb.toString());
                    return objInvoke;
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("群公告: 获取原生群服务失败 " + th);
                    return null;
                }
            }
        }
        return null;
    }

    private static java.lang.String feedsArrToJson(java.lang.Object obj) {
        com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
        java.lang.Object objFieldValue = fieldValue(obj, "feeds");
        if (objFieldValue instanceof java.util.Collection) {
            java.util.Iterator it = ((java.util.Collection) objFieldValue).iterator();
            while (it.hasNext()) {
                jsonArray.add(feedToJson(it.next()));
            }
        }
        return jsonArray.toString();
    }

    /* JADX WARN: Code duplicated, block: B:40:0x0186 A[Catch: all -> 0x02b5, TryCatch #3 {all -> 0x02b5, blocks: (B:11:0x004c, B:13:0x008c, B:15:0x00b8, B:16:0x00dd, B:19:0x00f0, B:23:0x011d, B:25:0x012a, B:27:0x0132, B:29:0x0137, B:30:0x014e, B:31:0x0155, B:33:0x0159, B:38:0x016f, B:40:0x0186, B:42:0x019b, B:44:0x01a0, B:46:0x01a7, B:54:0x01cf, B:56:0x01db, B:58:0x01df, B:60:0x01e3, B:62:0x01ec, B:64:0x01f8, B:65:0x01fe, B:67:0x0204, B:76:0x0238, B:80:0x0255, B:84:0x0264, B:68:0x0210, B:70:0x0214, B:72:0x0220, B:73:0x0226, B:75:0x022c, B:87:0x0281, B:52:0x01b3, B:22:0x0106), top: B:106:0x004c, outer: #0, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:42:0x019b A[Catch: all -> 0x02b5, TRY_LEAVE, TryCatch #3 {all -> 0x02b5, blocks: (B:11:0x004c, B:13:0x008c, B:15:0x00b8, B:16:0x00dd, B:19:0x00f0, B:23:0x011d, B:25:0x012a, B:27:0x0132, B:29:0x0137, B:30:0x014e, B:31:0x0155, B:33:0x0159, B:38:0x016f, B:40:0x0186, B:42:0x019b, B:44:0x01a0, B:46:0x01a7, B:54:0x01cf, B:56:0x01db, B:58:0x01df, B:60:0x01e3, B:62:0x01ec, B:64:0x01f8, B:65:0x01fe, B:67:0x0204, B:76:0x0238, B:80:0x0255, B:84:0x0264, B:68:0x0210, B:70:0x0214, B:72:0x0220, B:73:0x0226, B:75:0x022c, B:87:0x0281, B:52:0x01b3, B:22:0x0106), top: B:106:0x004c, outer: #0, inners: #1 }] */
    /* JADX WARN: Code duplicated, block: B:53:0x01cd  */
    /* JADX WARN: Code duplicated, block: B:91:0x02a1  */
    /* JADX WARN: Code duplicated, block: B:93:0x02b3 A[RETURN] */
    /* JADX WARN: Instruction removed from duplicated block: B:91:0x02a1, please report this as an issue */
    public static java.lang.String fetchGroupNotices(java.lang.String str) {
        java.lang.String str2;
        java.lang.String str3;
        java.lang.reflect.Method methodFindMethod;
        java.lang.String strFetchBulletinsViaWeb;
        long jGroupCodeOf = groupCodeOf(str);
        if (jGroupCodeOf == 0) {
            com.tencent.qqlitepro.util.Log.w("群公告: 无法解析群号 groupCode（groupId=" + str + "）");
            return null;
        }
        try {
            if (!ensureGroupBulletinListenerRegistered()) {
                com.tencent.qqlitepro.util.Log.w("群公告: 群公告监听未就绪");
                return null;
            }
            java.lang.Object objKernelGroupApiService = kernelGroupApiService();
            com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter = new com.tencent.qqlitepro.http.QqKernel.BulletinWaiter();
            sWaiters.put(java.lang.String.valueOf(jGroupCodeOf), bulletinWaiter);
            try {
                java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
                java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda8());
                java.lang.Object objNativeGroupService = nativeGroupService(objKernelGroupApiService);
                java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.GroupBulletinListReq");
                java.lang.Object objNewInstance = cls2.newInstance();
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "startIndex", 0);
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "num", 50);
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "needInstructionsForJoinGroup", 0);
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "needPublisherInfo", 0);
                if (objNativeGroupService != null) {
                    str2 = "群公告: 等待公告数据超时 groupCode=";
                    str3 = "群公告: getGroupBulletin 抛异常: ";
                    java.lang.reflect.Method methodFindMethod2 = findMethod(objNativeGroupService.getClass(), "getGroupBulletinList", java.lang.Long.TYPE, java.lang.String.class, java.lang.String.class, cls2, cls);
                    if (methodFindMethod2 != null) {
                        java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
                        int[] iArr = {-1};
                        java.lang.Object objNewProxyInstance2 = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda9(iArr, countDownLatch));
                        methodFindMethod2.setAccessible(true);
                        try {
                            java.lang.String strSelfUid = selfUid();
                            java.lang.Object[] objArr = new java.lang.Object[5];
                            objArr[0] = java.lang.Long.valueOf(jGroupCodeOf);
                            if (strSelfUid == null) {
                                strSelfUid = "";
                            }
                            objArr[1] = strSelfUid;
                            objArr[2] = java.lang.String.valueOf(jGroupCodeOf);
                            objArr[3] = objNewInstance;
                            objArr[4] = objNewProxyInstance2;
                            methodFindMethod2.invoke(objNativeGroupService, objArr);
                        } catch (java.lang.reflect.InvocationTargetException e) {
                            com.tencent.qqlitepro.util.Log.w("群公告: getGroupBulletinList 抛异常: " + chain(e.getCause()));
                        }
                        bulletinWaiter.latch.await(2000L, java.util.concurrent.TimeUnit.MILLISECONDS);
                        if (bulletinWaiter.listResult == null) {
                            if (!countDownLatch.await(2000L, java.util.concurrent.TimeUnit.MILLISECONDS) || iArr[0] == 0) {
                                bulletinWaiter.latch.await(2000L, java.util.concurrent.TimeUnit.MILLISECONDS);
                            } else {
                                com.tencent.qqlitepro.util.Log.w("群公告: 全量列表接口失败 code=" + iArr[0] + "，回退单条接口");
                            }
                        }
                        if (bulletinWaiter.listResult != null) {
                            java.lang.String strFeedsArrToJson = feedsArrToJson(bulletinWaiter.listResult);
                            sWaiters.remove(java.lang.String.valueOf(jGroupCodeOf));
                            return strFeedsArrToJson;
                        }
                    }
                    methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.api.IGroupService"), "getGroupBulletin", java.lang.Long.TYPE, cls);
                    if (methodFindMethod == null) {
                        methodFindMethod = findMethod(objKernelGroupApiService.getClass(), "getGroupBulletin", java.lang.Long.TYPE, cls);
                    }
                    if (methodFindMethod != null) {
                        methodFindMethod.setAccessible(true);
                        try {
                            java.lang.Object[] objArr2 = new java.lang.Object[2];
                            try {
                                objArr2[0] = java.lang.Long.valueOf(jGroupCodeOf);
                                objArr2[1] = objNewProxyInstance;
                                methodFindMethod.invoke(objKernelGroupApiService, objArr2);
                            } catch (java.lang.Throwable e2) {
                                com.tencent.qqlitepro.util.Log.w(str3 + chain(e2));
                            }
                        } catch (java.lang.Throwable e3) {
                            com.tencent.qqlitepro.util.Log.w(str3 + chain(e3));
                        }
                    }
                    if (bulletinWaiter.latch.await(9000L, java.util.concurrent.TimeUnit.MILLISECONDS) || (bulletinWaiter.listResult == null && bulletinWaiter.change == null)) {
                        com.tencent.qqlitepro.util.Log.w(str2 + jGroupCodeOf);
                        sWaiters.remove(java.lang.String.valueOf(jGroupCodeOf));
                        strFetchBulletinsViaWeb = fetchBulletinsViaWeb(jGroupCodeOf);
                        if (strFetchBulletinsViaWeb != null) {
                            return null;
                        }
                        com.tencent.qqlitepro.util.Log.i("群公告: web list_announce 取回全量公告 groupCode=" + jGroupCodeOf);
                        return strFetchBulletinsViaWeb;
                    }
                    com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
                    if (bulletinWaiter.listResult != null) {
                        java.lang.Object objFieldValue = fieldValue(bulletinWaiter.listResult, "feeds");
                        if (objFieldValue instanceof java.util.Collection) {
                            java.util.Iterator it = ((java.util.Collection) objFieldValue).iterator();
                            while (it.hasNext()) {
                                jsonArray.add(feedToJson(it.next()));
                            }
                        }
                    } else if (bulletinWaiter.change != null) {
                        java.lang.Object objFieldValue2 = fieldValue(bulletinWaiter.change, "feedsRecords");
                        if (objFieldValue2 instanceof java.util.Collection) {
                            java.util.Iterator it2 = ((java.util.Collection) objFieldValue2).iterator();
                            while (it2.hasNext()) {
                                jsonArray.add(recordToJson(it2.next()));
                            }
                        }
                    }
                    java.lang.StringBuilder sb = new java.lang.StringBuilder();
                    sb.append("群公告: 内核路径返回条数=");
                    sb.append(jsonArray.size());
                    sb.append(" (listResult=");
                    sb.append(bulletinWaiter.listResult != null);
                    sb.append(" change=");
                    sb.append(bulletinWaiter.change != null);
                    sb.append(")");
                    com.tencent.qqlitepro.util.Log.i(sb.toString());
                    java.lang.String string = jsonArray.toString();
                    sWaiters.remove(java.lang.String.valueOf(jGroupCodeOf));
                    return string;
                }
                str2 = "群公告: 等待公告数据超时 groupCode=";
                str3 = "群公告: getGroupBulletin 抛异常: ";
                methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.api.IGroupService"), "getGroupBulletin", java.lang.Long.TYPE, cls);
                if (methodFindMethod == null) {
                    methodFindMethod = findMethod(objKernelGroupApiService.getClass(), "getGroupBulletin", java.lang.Long.TYPE, cls);
                }
                if (methodFindMethod != null) {
                    methodFindMethod.setAccessible(true);
                    java.lang.Object[] objArr3 = new java.lang.Object[2];
                    objArr3[0] = java.lang.Long.valueOf(jGroupCodeOf);
                    objArr3[1] = objNewProxyInstance;
                    methodFindMethod.invoke(objKernelGroupApiService, objArr3);
                }
                if (bulletinWaiter.latch.await(9000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                }
                com.tencent.qqlitepro.util.Log.w(str2 + jGroupCodeOf);
                sWaiters.remove(java.lang.String.valueOf(jGroupCodeOf));
                strFetchBulletinsViaWeb = fetchBulletinsViaWeb(jGroupCodeOf);
                if (strFetchBulletinsViaWeb != null) {
                    return null;
                }
                com.tencent.qqlitepro.util.Log.i("群公告: web list_announce 取回全量公告 groupCode=" + jGroupCodeOf);
                return strFetchBulletinsViaWeb;
            } catch (java.lang.Throwable th) {
                sWaiters.remove(java.lang.String.valueOf(jGroupCodeOf));
                throw th;
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("拉取群公告失败: " + chain(th2));
            return null;
        }
    }

    static /* synthetic */ java.lang.Object lambda$fetchGroupNotices$10(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if ("onResult".equals(method.getName()) && objArr != null) {
            java.lang.StringBuilder sb = new java.lang.StringBuilder("群公告: 公告请求 onResult args=");
            sb.append(objArr.length);
            sb.append(" code=");
            sb.append(objArr.length > 0 ? objArr[0] : null);
            sb.append(" msg=");
            sb.append(objArr.length > 1 ? objArr[1] : null);
            com.tencent.qqlitepro.util.Log.i(sb.toString());
        }
        return null;
    }

    static /* synthetic */ java.lang.Object lambda$fetchGroupNotices$11(int[] iArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if ("onResult".equals(method.getName()) && objArr != null && objArr.length > 0) {
            java.lang.Object obj2 = objArr[0];
            iArr[0] = obj2 instanceof java.lang.Number ? ((java.lang.Number) obj2).intValue() : -1;
            com.tencent.qqlitepro.util.Log.i("群公告: getGroupBulletinList onResult code=" + iArr[0]);
        }
        countDownLatch.countDown();
        return null;
    }

    private static com.google.gson.JsonObject feedToJson(java.lang.Object obj) {
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        if (obj == null) {
            return jsonObject;
        }
        java.lang.Object objFieldValue = fieldValue(obj, "msg");
        jsonObject.addProperty("feedId", strOf(fieldValue(obj, "feedId")));
        jsonObject.addProperty("type", java.lang.Integer.valueOf(intOf(fieldValue(obj, "type"))));
        jsonObject.addProperty("publishTime", java.lang.Long.valueOf(longOf(fieldValue(obj, "publishTime"))));
        jsonObject.addProperty("pinned", java.lang.Integer.valueOf(intOf(fieldValue(obj, "pinned"))));
        jsonObject.addProperty("uin", java.lang.Long.valueOf(longOf(fieldValue(obj, "uin"))));
        jsonObject.addProperty("readNum", java.lang.Integer.valueOf(intOf(fieldValue(obj, "readNum"))));
        jsonObject.addProperty("title", strOf(fieldValue(objFieldValue, "title")));
        jsonObject.addProperty("text", strOf(fieldValue(objFieldValue, "text")));
        jsonObject.addProperty("textFace", strOf(fieldValue(objFieldValue, "textFace")));
        com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
        java.lang.Object objFieldValue2 = fieldValue(objFieldValue, "pics");
        if (objFieldValue2 instanceof java.util.Collection) {
            for (java.lang.Object obj2 : (java.util.Collection) objFieldValue2) {
                java.lang.String strStrOf = strOf(fieldValue(obj2, "url"));
                if (strStrOf.isEmpty()) {
                    strStrOf = strOf(fieldValue(obj2, "picUrl"));
                }
                if (strStrOf.isEmpty()) {
                    java.lang.String strStrOf2 = strOf(fieldValue(obj2, "id"));
                    if (!strStrOf2.isEmpty()) {
                        jsonArray.add(strStrOf2);
                    }
                } else {
                    jsonArray.add(strStrOf);
                }
            }
        }
        jsonObject.add("pics", jsonArray);
        return jsonObject;
    }

    private static com.google.gson.JsonObject recordToJson(java.lang.Object obj) {
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        if (obj == null) {
            return jsonObject;
        }
        java.lang.Object objFieldValue = fieldValue(obj, "feedsMsg");
        jsonObject.addProperty("feedsId", strOf(fieldValue(obj, "feedsId")));
        jsonObject.addProperty("fromUid", strOf(fieldValue(obj, "fromUid")));
        jsonObject.addProperty("createTime", java.lang.Integer.valueOf(intOf(fieldValue(obj, "createTime"))));
        jsonObject.addProperty("modifyTime", java.lang.Integer.valueOf(intOf(fieldValue(obj, "modifyTime"))));
        jsonObject.addProperty("setTop", java.lang.Integer.valueOf(intOf(fieldValue(obj, "setTop"))));
        jsonObject.addProperty("groupCode", java.lang.Long.valueOf(longOf(fieldValue(obj, "groupCode"))));
        jsonObject.addProperty("feedsType", java.lang.Integer.valueOf(intOf(fieldValue(objFieldValue, "feedsType"))));
        com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
        java.lang.Object objFieldValue2 = fieldValue(objFieldValue, "feedsContents");
        if (objFieldValue2 instanceof java.util.Collection) {
            for (java.lang.Object obj2 : (java.util.Collection) objFieldValue2) {
                com.google.gson.JsonObject jsonObject2 = new com.google.gson.JsonObject();
                jsonObject2.addProperty("contentType", java.lang.Integer.valueOf(intOf(fieldValue(obj2, "contentType"))));
                jsonObject2.addProperty("contentValue", strOf(fieldValue(obj2, "contentValue")));
                jsonObject2.addProperty("picUrl", strOf(fieldValue(obj2, "picUrl")));
                jsonObject2.addProperty("fileUrl", strOf(fieldValue(obj2, "fileUrl")));
                jsonObject2.addProperty("picId", strOf(fieldValue(obj2, "picId")));
                jsonArray.add(jsonObject2);
            }
        }
        jsonObject.add("contents", jsonArray);
        return jsonObject;
    }

    private static java.lang.String fetchBulletinsViaWeb(long j) {
        try {
            java.lang.String strSelfUin = selfUin();
            java.lang.String strSkeyTicket = skeyTicket(null);
            if (strSelfUin != null && !strSelfUin.isEmpty() && strSkeyTicket != null && !strSkeyTicket.isEmpty()) {
                int iBkn = bkn(strSkeyTicket);
                java.lang.String strSkeyTicket2 = skeyTicket("qun.qq.com");
                java.lang.String strPt4Token = pt4Token("qun.qq.com");
                java.lang.StringBuilder sb = new java.lang.StringBuilder("群公告: web票据 uin=");
                sb.append(strSelfUin);
                sb.append(" skey=");
                sb.append(strSkeyTicket);
                sb.append(" bkn=");
                sb.append(iBkn);
                sb.append(" pskey=");
                java.lang.String str = "null";
                sb.append(strSkeyTicket2 == null ? "null" : strSkeyTicket2);
                sb.append(" ptToken=");
                if (strPt4Token != null) {
                    str = strPt4Token;
                }
                sb.append(str);
                com.tencent.qqlitepro.util.Log.i(sb.toString());
                java.lang.StringBuilder sb2 = new java.lang.StringBuilder("uin=o");
                sb2.append(strSelfUin);
                sb2.append("; skey=");
                sb2.append(strSkeyTicket);
                if (strSkeyTicket2 != null && !strSkeyTicket2.isEmpty()) {
                    sb2.append("; p_skey=");
                    sb2.append(strSkeyTicket2);
                }
                if (strPt4Token != null && !strPt4Token.isEmpty()) {
                    sb2.append("; pt4_token=");
                    sb2.append(strPt4Token);
                }
                java.lang.String strHttpGet = httpGet("https://web.qun.qq.com/cgi-bin/announce/get_t_list?bkn=" + iBkn + "&qid=" + j + "&ft=23&s=-1&n=100", sb2.toString());
                if (strHttpGet == null) {
                    com.tencent.qqlitepro.util.Log.w("群公告: web get_t_list 无响应");
                    return null;
                }
                com.google.gson.JsonArray webFeeds = parseWebFeeds(strHttpGet);
                if (webFeeds != null && webFeeds.size() != 0) {
                    com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
                    for (com.google.gson.JsonElement jsonElement : webFeeds) {
                        com.google.gson.JsonObject asJsonObject = jsonElement instanceof com.google.gson.JsonObject ? jsonElement.getAsJsonObject() : null;
                        if (asJsonObject != null) {
                            jsonArray.add(webFeedToJson(asJsonObject));
                        }
                    }
                    if (jsonArray.size() == 0) {
                        return null;
                    }
                    return jsonArray.toString();
                }
                com.tencent.qqlitepro.util.Log.w("群公告: web get_t_list 未解析到公告，raw=" + strHttpGet);
                return null;
            }
            java.lang.StringBuilder sb3 = new java.lang.StringBuilder("群公告: web 拉取无登录票据（uin=");
            sb3.append(strSelfUin);
            sb3.append(" skey空=");
            sb3.append(strSkeyTicket == null);
            com.tencent.qqlitepro.util.Log.w(sb3.toString());
            return null;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("群公告: web 拉取异常 " + chain(th));
            return null;
        }
    }

    private static com.google.gson.JsonArray parseWebFeeds(java.lang.String str) {
        try {
            com.google.gson.JsonElement string = com.google.gson.JsonParser.parseString(str);
            if (!string.isJsonObject()) {
                return null;
            }
            com.google.gson.JsonObject asJsonObject = string.getAsJsonObject();
            com.google.gson.JsonArray jsonArray = getJsonArray(asJsonObject, "feeds");
            if (jsonArray != null) {
                return jsonArray;
            }
            com.google.gson.JsonElement jsonElement = asJsonObject.get("t_list");
            if (jsonElement instanceof com.google.gson.JsonObject) {
                com.google.gson.JsonObject asJsonObject2 = jsonElement.getAsJsonObject();
                com.google.gson.JsonArray jsonArray2 = getJsonArray(asJsonObject2, "feeds");
                jsonArray = jsonArray2 == null ? getJsonArray(asJsonObject2, "sec") : jsonArray2;
            }
            if (jsonArray != null) {
                return jsonArray;
            }
            com.google.gson.JsonElement jsonElement2 = asJsonObject.get("result");
            if ((jsonElement2 instanceof com.google.gson.JsonObject) && (jsonArray = getJsonArray(jsonElement2.getAsJsonObject(), "t_list")) == null) {
                jsonArray = getJsonArray(jsonElement2.getAsJsonObject(), "feeds");
            }
            if (jsonArray != null) {
                return jsonArray;
            }
            com.google.gson.JsonElement jsonElement3 = asJsonObject.get("data");
            return jsonElement3 instanceof com.google.gson.JsonObject ? getJsonArray(jsonElement3.getAsJsonObject(), "feeds") : jsonArray;
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static com.google.gson.JsonArray getJsonArray(com.google.gson.JsonObject jsonObject, java.lang.String str) {
        com.google.gson.JsonElement jsonElement = jsonObject.get(str);
        if (jsonElement instanceof com.google.gson.JsonArray) {
            return jsonElement.getAsJsonArray();
        }
        return null;
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:33:0x009a  */
    private static java.lang.String htmlUnescape(java.lang.String str) {
        int iIndexOf;
        java.lang.String str2;
        if (str == null || str.isEmpty() || str.indexOf(38) < 0) {
            return str;
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder(str.length());
        int length = str.length();
        int i = 0;
        while (i < length) {
            char cCharAt = str.charAt(i);
            if (cCharAt == '&' && (iIndexOf = str.indexOf(59, i)) > i && iIndexOf - i <= 10) {
                java.lang.String strSubstring = str.substring(i + 1, iIndexOf);
                java.lang.String str3 = null;
                if (strSubstring.length() > 2 && (strSubstring.startsWith("#x") || strSubstring.startsWith("#X"))) {
                    try {
                        str2 = new java.lang.String(java.lang.Character.toChars(java.lang.Integer.parseInt(strSubstring.substring(2), 16)));
                        str3 = str2;
                    } catch (java.lang.Throwable unused) {
                    }
                } else if (strSubstring.length() > 1 && strSubstring.charAt(0) == '#') {
                    str2 = new java.lang.String(java.lang.Character.toChars(java.lang.Integer.parseInt(strSubstring.substring(1))));
                    str3 = str2;
                } else {
                    strSubstring.hashCode();
                    switch (strSubstring) {
                        case "gt":
                            str3 = ">";
                            break;
                        case "lt":
                            str3 = "<";
                            break;
                        case "amp":
                            str3 = "&";
                            break;
                        case "apos":
                            str3 = "'";
                            break;
                        case "nbsp":
                            str3 = " ";
                            break;
                        case "quot":
                            str3 = "\"";
                            break;
                    }
                }
                if (str3 != null) {
                    sb.append(str3);
                    i = iIndexOf + 1;
                    /*
                     * ★ 关键修复（「群公告每行开头多出一个 &」的根因）★
                     *
                     * 原实现这里没有 continue/else：
                     *   if (str3 != null) {
                     *       sb.append(str3);      // 追加解码结果
                     *       i = iIndexOf + 1;     // 跳过实体
                     *   }
                     *   sb.append(cCharAt);       // ← 又追加了一次 '&'！
                     *   i++;
                     *
                     * 结果每成功解码一个实体，都会多输出一个 '&'，
                     * 于是 "&#10;"（换行实体）解码后变成 "&\n" ——
                     * 表现为每行开头多一个 &。
                     *
                     * 正确做法：解码成功就 continue，不再落入下方 append。
                     */
                    continue;
                }
            }
            sb.append(cCharAt);
            i++;
        }
        return sb.toString();
    }

    private static com.google.gson.JsonObject webFeedToJson(com.google.gson.JsonObject jsonObject) {
        java.lang.String asString;
        com.google.gson.JsonObject asJsonObject = jsonObject;
        com.google.gson.JsonObject jsonObject2 = new com.google.gson.JsonObject();
        try {
            com.google.gson.JsonElement jsonElement = asJsonObject.get("feed");
            if (jsonElement instanceof com.google.gson.JsonObject) {
                asJsonObject = jsonElement.getAsJsonObject();
            } else {
                com.google.gson.JsonElement jsonElement2 = asJsonObject.get("detail");
                if (jsonElement2 instanceof com.google.gson.JsonObject) {
                    asJsonObject = jsonElement2.getAsJsonObject();
                }
            }
            jsonObject2.addProperty("feedId", strOr(asJsonObject, "feedId", "fid"));
            jsonObject2.addProperty("pinned", java.lang.Integer.valueOf(intOr(asJsonObject, "pinType", "pinn", "pinned")));
            jsonObject2.addProperty("publishTime", java.lang.Long.valueOf(feedTimeOr(asJsonObject, "pubt", "publishTime", "publish_time", "time")));
            long jLongOr = longOr(asJsonObject, "u", "uin", "publisherUin", "fromUin");
            if (jLongOr == 0) {
                jLongOr = longOr(firstObj(asJsonObject, "member"), "uin");
            }
            jsonObject2.addProperty("uin", java.lang.Long.valueOf(jLongOr));
            jsonObject2.addProperty("type", java.lang.Integer.valueOf(intOr(asJsonObject, "announceType", "type")));
            jsonObject2.addProperty("readNum", java.lang.Integer.valueOf(intOr(asJsonObject, "readNum", "viewNum")));
            com.google.gson.JsonObject jsonObjectFirstObj = firstObj(asJsonObject, "msg", "feedMsg", "contentText");
            if (jsonObjectFirstObj == null) {
                jsonObjectFirstObj = asJsonObject;
            }
            java.lang.String strStrOr = strOr(jsonObjectFirstObj, "text", "content");
            java.lang.String strStrOr2 = strOr(jsonObjectFirstObj, "title");
            if (strStrOr.isEmpty() && strStrOr2.isEmpty()) {
                strStrOr = strOr(asJsonObject, "detailContent", "htmlText");
            }
            jsonObject2.addProperty("title", htmlUnescape(strStrOr2));
            jsonObject2.addProperty("text", htmlUnescape(strStrOr));
            jsonObject2.addProperty("textFace", strOr(jsonObjectFirstObj, "face", "textFace"));
            com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
            com.google.gson.JsonArray jsonArray2 = getJsonArray(jsonObjectFirstObj, "pics");
            if (jsonArray2 == null) {
                jsonArray2 = getJsonArray(asJsonObject, "pics");
            }
            if (jsonArray2 != null) {
                for (com.google.gson.JsonElement jsonElement3 : jsonArray2) {
                    if (jsonElement3.isJsonObject()) {
                        asString = strOr(jsonElement3.getAsJsonObject(), "url", "picUrl", "originUrl", "id", "picId");
                    } else {
                        asString = jsonElement3.getAsString();
                    }
                    if (!asString.isEmpty()) {
                        jsonArray.add(asString);
                    }
                }
            }
            jsonObject2.add("pics", jsonArray);
        } catch (java.lang.Throwable unused) {
        }
        return jsonObject2;
    }

    private static java.lang.String strOr(com.google.gson.JsonObject jsonObject, java.lang.String... strArr) {
        java.lang.String asString;
        if (jsonObject == null) {
            return "";
        }
        for (java.lang.String str : strArr) {
            com.google.gson.JsonElement jsonElement = jsonObject.get(str);
            if (jsonElement != null && !jsonElement.isJsonNull() && (asString = jsonElement.getAsString()) != null && !asString.isEmpty()) {
                return asString;
            }
        }
        return "";
    }

    private static int intOr(com.google.gson.JsonObject jsonObject, java.lang.String... strArr) {
        if (jsonObject == null) {
            return 0;
        }
        java.lang.String strStrOr = strOr(jsonObject, strArr);
        if (strStrOr.isEmpty()) {
            return 0;
        }
        try {
            return (int) java.lang.Long.parseLong(strStrOr);
        } catch (java.lang.Throwable unused) {
            return 0;
        }
    }

    private static long longOr(com.google.gson.JsonObject jsonObject, java.lang.String... strArr) {
        if (jsonObject == null) {
            return 0L;
        }
        java.lang.String strStrOr = strOr(jsonObject, strArr);
        if (strStrOr.isEmpty()) {
            return 0L;
        }
        try {
            try {
                return (long) java.lang.Double.parseDouble(strStrOr);
            } catch (java.lang.Throwable unused) {
                return 0L;
            }
        } catch (java.lang.Throwable unused2) {
            try {
                java.text.SimpleDateFormat simpleDateFormat = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                simpleDateFormat.setTimeZone(java.util.TimeZone.getTimeZone("Asia/Shanghai"));
                return simpleDateFormat.parse(strStrOr).getTime() / 1000;
            } catch (java.lang.Throwable th) {
                return 0L;
            }
        }
    }

    private static com.google.gson.JsonObject firstObj(com.google.gson.JsonObject jsonObject, java.lang.String... strArr) {
        if (jsonObject == null) {
            return null;
        }
        for (java.lang.String str : strArr) {
            com.google.gson.JsonElement jsonElement = jsonObject.get(str);
            if (jsonElement instanceof com.google.gson.JsonObject) {
                return jsonElement.getAsJsonObject();
            }
        }
        return null;
    }

    private static java.lang.String skeyTicket(java.lang.String str) {
        try {
            java.lang.Object objManagerOf = managerOf(cls("mqq.app.AppRuntime"), "mqq.manager.TicketManager");
            java.lang.StringBuilder sb = new java.lang.StringBuilder("群公告: skeyTicket domain=");
            sb.append(str == null ? "skey" : str);
            sb.append(" 管理器=");
            sb.append(objManagerOf);
            com.tencent.qqlitepro.util.Log.i(sb.toString());
            if (objManagerOf == null) {
                return "";
            }
            java.lang.String str2 = "null";
            if (str == null) {
                java.lang.String strSelfUin = selfUin();
                java.lang.reflect.Method method = objManagerOf.getClass().getMethod("getSkey", java.lang.String.class);
                method.setAccessible(true);
                java.lang.String str3 = (java.lang.String) method.invoke(objManagerOf, strSelfUin);
                java.lang.StringBuilder sb2 = new java.lang.StringBuilder("群公告: getSkey(");
                sb2.append(strSelfUin);
                sb2.append(") -> ");
                if (str3 != null) {
                    str2 = "len=" + str3.length();
                }
                sb2.append(str2);
                com.tencent.qqlitepro.util.Log.i(sb2.toString());
                return str3 == null ? "" : str3;
            }
            java.lang.reflect.Method method2 = objManagerOf.getClass().getMethod("getPskey", java.lang.String.class, java.lang.String.class);
            method2.setAccessible(true);
            java.lang.String str4 = (java.lang.String) method2.invoke(objManagerOf, str, selfUin());
            if (str4 == null || str4.isEmpty()) {
                str4 = (java.lang.String) method2.invoke(objManagerOf, str, "");
            }
            java.lang.StringBuilder sb3 = new java.lang.StringBuilder("群公告: getPskey(");
            sb3.append(str);
            sb3.append(",uin)->");
            if (str4 != null) {
                str2 = "len=" + str4.length();
            }
            sb3.append(str2);
            com.tencent.qqlitepro.util.Log.i(sb3.toString());
            return str4 == null ? "" : str4;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("群公告: skeyTicket 异常 " + chain(th));
            return "";
        }
    }

    private static java.lang.String pt4Token(java.lang.String str) {
        try {
            java.lang.Object objManagerOf = managerOf(cls("mqq.app.AppRuntime"), "mqq.manager.TicketManager");
            if (objManagerOf == null) {
                return "";
            }
            java.lang.reflect.Method method = objManagerOf.getClass().getMethod("getPt4Token", java.lang.String.class, java.lang.String.class);
            method.setAccessible(true);
            return (java.lang.String) method.invoke(objManagerOf, str, "");
        } catch (java.lang.Throwable unused) {
            return "";
        }
    }

    private static java.lang.Object managerOf(java.lang.Class<?> cls, java.lang.String str) {
        try {
            java.lang.Object objCurrentAppRuntime = currentAppRuntime();
            if (objCurrentAppRuntime == null) {
                return null;
            }
            java.lang.reflect.Method methodFindMethod = findMethod(cls, "getManager", java.lang.Integer.TYPE);
            if (methodFindMethod == null) {
                methodFindMethod = objCurrentAppRuntime.getClass().getMethod("getManager", java.lang.Integer.TYPE);
            }
            if (methodFindMethod == null) {
                return null;
            }
            methodFindMethod.setAccessible(true);
            return methodFindMethod.invoke(objCurrentAppRuntime, 2);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static java.lang.Object currentAppRuntime() {
        try {
            java.lang.Class<?> cls = cls("mqq.app.MobileQQ");
            java.lang.Object objInvoke = cls.getMethod("getMobileQQ", new java.lang.Class[0]).invoke(null, new java.lang.Object[0]);
            if (objInvoke == null) {
                return null;
            }
            return cls.getMethod("waitAppRuntime", new java.lang.Class[0]).invoke(objInvoke, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static int bkn(java.lang.String str) {
        int iCharAt = 5381;
        for (int i = 0; i < str.length(); i++) {
            iCharAt += (iCharAt << 5) + str.charAt(i);
        }
        return Integer.MAX_VALUE & iCharAt;
    }

    private static java.lang.String httpPost(java.lang.String str, java.lang.String str2, java.lang.String str3) {
        java.net.HttpURLConnection httpURLConnection;
        try {
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setRequestMethod("POST");
                httpURLConnection.setDoOutput(true);
                httpURLConnection.setConnectTimeout(6000);
                httpURLConnection.setReadTimeout(6000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
                httpURLConnection.setRequestProperty("Referer", "https://qun.qq.com/member.html");
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) QQ/9.2.5 (''; '')");
                httpURLConnection.setRequestProperty("Accept", "application/json, text/plain, */*");
                if (str2 != null && !str2.isEmpty()) {
                    httpURLConnection.setRequestProperty("Cookie", str2);
                }
                java.io.OutputStream outputStream = httpURLConnection.getOutputStream();
                outputStream.write(str3.getBytes("UTF-8"));
                outputStream.flush();
                outputStream.close();
                int responseCode = httpURLConnection.getResponseCode();
                com.tencent.qqlitepro.util.Log.i("群公告: httpSend 状态码 " + responseCode + " url=" + str);
                java.io.InputStream errorStream = (responseCode < 200 || responseCode >= 300) ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
                if (errorStream == null) {
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                    return null;
                }
                java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(errorStream, "UTF-8"));
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                while (true) {
                    java.lang.String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                }
                bufferedReader.close();
                java.lang.String string = sb.toString();
                if (httpURLConnection != null) {
                    try {
                        httpURLConnection.disconnect();
                    } catch (java.lang.Throwable unused2) {
                    }
                }
                return string;
            } catch (java.lang.Throwable th) {
                java.lang.Throwable thRethrow = th;
                try {
                    com.tencent.qqlitepro.util.Log.w("群公告: httpPost 失败 url=" + str + " -> " + thRethrow);
                    return null;
                } finally {
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (java.lang.Throwable unused3) {
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th2) {
            java.lang.Throwable thRethrow2 = th2;
            httpURLConnection = null;
        }
        return null;
    }

    private static java.lang.String httpGet(java.lang.String str, java.lang.String str2) {
        java.net.HttpURLConnection httpURLConnection;
        try {
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setConnectTimeout(6000);
                httpURLConnection.setReadTimeout(6000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.setRequestProperty("Referer", "https://qun.qq.com/member.html");
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android) QQ/9.2.5 (''; '')");
                httpURLConnection.setRequestProperty("Accept", "application/json, text/plain, */*");
                if (str2 != null && !str2.isEmpty()) {
                    httpURLConnection.setRequestProperty("Cookie", str2);
                }
                int responseCode = httpURLConnection.getResponseCode();
                com.tencent.qqlitepro.util.Log.i("群公告: httpSend 状态码 " + responseCode + " url=" + str);
                java.io.InputStream errorStream = (responseCode < 200 || responseCode >= 300) ? httpURLConnection.getErrorStream() : httpURLConnection.getInputStream();
                if (errorStream == null) {
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                    return null;
                }
                java.io.BufferedReader bufferedReader = new java.io.BufferedReader(new java.io.InputStreamReader(errorStream, "UTF-8"));
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                while (true) {
                    java.lang.String line = bufferedReader.readLine();
                    if (line == null) {
                        break;
                    }
                    sb.append(line);
                }
                bufferedReader.close();
                java.lang.String string = sb.toString();
                if (httpURLConnection != null) {
                    try {
                        httpURLConnection.disconnect();
                    } catch (java.lang.Throwable unused2) {
                    }
                }
                return string;
            } catch (java.lang.Throwable thRethrow2) {
                try {
                    com.tencent.qqlitepro.util.Log.w("群公告: httpGet 失败 url=" + str + " -> " + thRethrow2);
                    return null;
                } finally {
                    if (httpURLConnection != null) {
                        try {
                            httpURLConnection.disconnect();
                        } catch (java.lang.Throwable unused3) {
                        }
                    }
                }
            }
        } catch (java.lang.Throwable th2) {
            java.lang.Throwable thRethrow3 = th2;
            httpURLConnection = null;
        }
        return null;
    }

    public static void deliverAllBulletins(java.lang.Object obj) {
        if (obj == null) {
            return;
        }
        try {
            long jLongOf = longOf(fieldValue(obj, "groupCode"));
            if (jLongOf == 0) {
                return;
            }
            java.lang.Object objNewInstance = cls("com.tencent.qqnt.kernel.nativeinterface.GroupBulletin").newInstance();
            java.util.ArrayList<java.lang.Object> arrayListBuildRecordsFromFeeds = buildRecordsFromFeeds(jLongOf, fieldValue(obj, "feeds"));
            if (!arrayListBuildRecordsFromFeeds.isEmpty()) {
                sBulletinCache.put(java.lang.String.valueOf(jLongOf), new com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry(arrayListBuildRecordsFromFeeds, java.lang.System.currentTimeMillis()));
            }
            de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "feedsRecords", arrayListBuildRecordsFromFeeds);
            java.lang.Class<?> cls = cls("momoi.mod.qqpro.api.GroupBulletinApi");
            java.lang.Object staticObjectField = de.robv.android.xposed.XposedHelpers.getStaticObjectField(cls, "INSTANCE");
            java.lang.reflect.Method declaredMethod = cls.getDeclaredMethod("flatten", cls("com.tencent.qqnt.kernel.nativeinterface.GroupBulletin"));
            declaredMethod.setAccessible(true);
            java.lang.Object objInvoke = declaredMethod.invoke(staticObjectField, objNewInstance);
            java.lang.reflect.Method declaredMethod2 = cls.getDeclaredMethod("deliver", java.lang.Long.TYPE, java.util.List.class);
            declaredMethod2.setAccessible(true);
            declaredMethod2.invoke(staticObjectField, java.lang.Long.valueOf(jLongOf), objInvoke);
            com.tencent.qqlitepro.util.Log.i("去除数量限制: 已注入全量公告 groupCode=" + jLongOf + " 条数=" + arrayListBuildRecordsFromFeeds.size());
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制注入失败: " + thRethrow3);
        }
    }

    private static java.util.ArrayList<java.lang.Object> buildRecordsFromFeeds(long j, java.lang.Object obj) {
        java.lang.String strStrOf;
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        if (!(obj instanceof java.util.Collection)) {
            return arrayList;
        }
        try {
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsRecord");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsMsg");
            java.lang.Class<?> cls3 = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsContent");
            java.util.Iterator it = ((java.util.Collection) obj).iterator();
            while (it.hasNext()) {
                java.lang.Object next = it.next();
                if (next != null) {
                    java.lang.Object objFieldValue = fieldValue(next, "msg");
                    java.lang.String strStrOf2 = strOf(fieldValue(objFieldValue, "text"));
                    if (strStrOf2.isEmpty()) {
                        strStrOf2 = strOf(fieldValue(objFieldValue, "title"));
                    }
                    java.util.ArrayList arrayList2 = new java.util.ArrayList();
                    if (strStrOf2 != null && !strStrOf2.isEmpty()) {
                        java.lang.Object objNewInstance = cls3.newInstance();
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "contentType", 0);
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "contentValue", strStrOf2);
                        arrayList2.add(objNewInstance);
                    }
                    java.lang.Object objFieldValue2 = fieldValue(objFieldValue, "pics");
                    if (objFieldValue2 instanceof java.util.Collection) {
                        for (java.lang.Object obj2 : (java.util.Collection) objFieldValue2) {
                            java.lang.String strStrOf3 = strOf(fieldValue(obj2, "url"));
                            if (strStrOf3.isEmpty()) {
                                strStrOf3 = strOf(fieldValue(obj2, "picUrl"));
                            }
                            if (strStrOf3.isEmpty()) {
                                strStrOf = strOf(fieldValue(obj2, "id"));
                                if (strStrOf.isEmpty()) {
                                    strStrOf = strOf(fieldValue(obj2, "picId"));
                                }
                            } else {
                                strStrOf = "";
                            }
                            java.lang.Object objNewInstance2 = cls3.newInstance();
                            java.util.Iterator it2 = it;
                            de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "contentType", 1);
                            de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "contentValue", "");
                            if (!strStrOf3.isEmpty() && strStrOf3.startsWith("http")) {
                                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "picUrl", strStrOf3);
                            } else {
                                if (!strStrOf.isEmpty()) {
                                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "picId", strStrOf);
                                }
                                it = it2;
                            }
                            arrayList2.add(objNewInstance2);
                            it = it2;
                        }
                    }
                    java.util.Iterator it3 = it;
                    java.lang.Object objNewInstance3 = cls2.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance3, "feedsContents", arrayList2);
                    java.lang.Object objNewInstance4 = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "feedsMsg", objNewInstance3);
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "feedsId", strOf(fieldValue(next, "feedId")));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "fromUid", strOf(fieldValue(next, "uin")));
                    int iEpochSec = (int) epochSec(fieldValue(next, "publishTime"));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "createTime", java.lang.Integer.valueOf(iEpochSec));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "modifyTime", java.lang.Integer.valueOf(iEpochSec));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "groupCode", java.lang.Long.valueOf(j));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "setTop", java.lang.Integer.valueOf(intOf(fieldValue(next, "pinned"))));
                    arrayList.add(objNewInstance4);
                    it = it3;
                }
            }
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: 内核 feeds 转换失败 " + chain(thRethrow3));
        }
        return arrayList;
    }

    private static java.util.ArrayList<java.lang.Object> fullRecordsViaKernel(long j, long j2) {
        java.lang.String strValueOf = java.lang.String.valueOf(j);
        try {
            ensureRichMediaListener();
            java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinWaiter> concurrentHashMap = sKernelListWaiters;
            com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter = concurrentHashMap.get(strValueOf);
            if (bulletinWaiter == null) {
                bulletinWaiter = new com.tencent.qqlitepro.http.QqKernel.BulletinWaiter();
                com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiterPutIfAbsent = concurrentHashMap.putIfAbsent(strValueOf, bulletinWaiter);
                if (bulletinWaiterPutIfAbsent != null) {
                    bulletinWaiter = bulletinWaiterPutIfAbsent;
                } else {
                    java.lang.Object objNativeGroupService = nativeGroupService(kernelGroupApiService());
                    java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
                    java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.GroupBulletinListReq");
                    java.lang.Object objNewInstance = cls2.newInstance();
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "startIndex", 0);
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "num", 50);
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "needInstructionsForJoinGroup", 0);
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "needPublisherInfo", 0);
                    java.lang.reflect.Method methodFindMethod = findMethod(objNativeGroupService.getClass(), "getGroupBulletinList", java.lang.Long.TYPE, java.lang.String.class, java.lang.String.class, cls2, cls);
                    if (methodFindMethod == null) {
                        concurrentHashMap.remove(strValueOf);
                        com.tencent.qqlitepro.util.Log.w("去除数量限制: 内核 getGroupBulletinList 方法未找到");
                        return null;
                    }
                    java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda7(bulletinWaiter));
                    methodFindMethod.setAccessible(true);
                    java.lang.String strSelfUid = selfUid();
                    java.lang.Object[] objArr = new java.lang.Object[5];
                    objArr[0] = java.lang.Long.valueOf(j);
                    if (strSelfUid == null) {
                        strSelfUid = "";
                    }
                    objArr[1] = strSelfUid;
                    objArr[2] = java.lang.String.valueOf(j);
                    objArr[3] = objNewInstance;
                    objArr[4] = objNewProxyInstance;
                    methodFindMethod.invoke(objNativeGroupService, objArr);
                }
            }
            bulletinWaiter.latch.await(j2, java.util.concurrent.TimeUnit.MILLISECONDS);
            concurrentHashMap.remove(strValueOf);
            java.lang.Object obj = bulletinWaiter.listResult;
            if (obj == null) {
                return null;
            }
            java.util.ArrayList<java.lang.Object> arrayListBuildRecordsFromFeeds = buildRecordsFromFeeds(j, fieldValue(obj, "feeds"));
            if (arrayListBuildRecordsFromFeeds.isEmpty()) {
                com.tencent.qqlitepro.util.Log.w("去除数量限制: 内核 getGroupBulletinList 返回空列表 gc=" + j);
                return null;
            }
            sBulletinCache.put(strValueOf, new com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry(arrayListBuildRecordsFromFeeds, java.lang.System.currentTimeMillis()));
            com.tencent.qqlitepro.util.Log.i("去除数量限制: 内核 getGroupBulletinList 取回全量公告 gc=" + j + " 条数=" + arrayListBuildRecordsFromFeeds.size());
            return arrayListBuildRecordsFromFeeds;
        } catch (java.lang.Throwable thRethrow3) {
            sKernelListWaiters.remove(strValueOf);
            com.tencent.qqlitepro.util.Log.w("去除数量限制: 内核全量接口失败 gc=" + j + " " + chain(thRethrow3));
            return null;
        }
    }

    static /* synthetic */ java.lang.Object lambda$fullRecordsViaKernel$12(com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        int iIntValue;
        if (!"onResult".equals(method.getName()) || objArr == null || objArr.length <= 0) {
            return null;
        }
        java.lang.Object obj2 = objArr[0];
        if (!(obj2 instanceof java.lang.Number) || (iIntValue = ((java.lang.Number) obj2).intValue()) == 0) {
            return null;
        }
        com.tencent.qqlitepro.util.Log.i("群公告: getGroupBulletinList onResult code=" + iIntValue);
        bulletinWaiter.latch.countDown();
        return null;
    }

    private static java.util.ArrayList<java.lang.Object> fullRecordsAny(long j) {
        java.util.ArrayList<java.lang.Object> arrayListCachedFullRecords = cachedFullRecords(j);
        if (arrayListCachedFullRecords != null) {
            return arrayListCachedFullRecords;
        }
        java.util.ArrayList<java.lang.Object> arrayListFullRecordsViaKernel = fullRecordsViaKernel(j, 3000L);
        return arrayListFullRecordsViaKernel != null ? arrayListFullRecordsViaKernel : fullRecordsViaWeb(j);
    }

    private static java.util.ArrayList<java.lang.Object> fullRecordsViaWeb(long j) {
        java.lang.String str;
        java.util.Iterator<com.google.gson.JsonElement> it;
        java.lang.String asString;
        java.lang.String str2 = "title";
        java.lang.String str3 = "pics";
        try {
            java.lang.String strValueOf = java.lang.String.valueOf(j);
            com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry bulletinCacheEntry = sBulletinCache.get(strValueOf);
            if (bulletinCacheEntry != null && java.lang.System.currentTimeMillis() - bulletinCacheEntry.atMs < BULLETIN_CACHE_TTL_MS) {
                return bulletinCacheEntry.records;
            }
            java.lang.String strFetchBulletinsViaWeb = fetchBulletinsViaWeb(j);
            if (strFetchBulletinsViaWeb == null) {
                if (bulletinCacheEntry != null) {
                    return bulletinCacheEntry.records;
                }
                return null;
            }
            com.google.gson.JsonArray asJsonArray = com.google.gson.JsonParser.parseString(strFetchBulletinsViaWeb).getAsJsonArray();
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsRecord");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsMsg");
            java.lang.Class<?> cls3 = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsContent");
            java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
            java.util.Iterator<com.google.gson.JsonElement> it2 = asJsonArray.iterator();
            while (it2.hasNext()) {
                com.google.gson.JsonElement next = it2.next();
                if (next instanceof com.google.gson.JsonObject) {
                    com.google.gson.JsonObject asJsonObject = next.getAsJsonObject();
                    java.lang.String strStrOr = strOr(asJsonObject, "text", str2);
                    java.lang.String strStrOr2 = strOr(asJsonObject, str2);
                    if (strStrOr.isEmpty()) {
                        strStrOr = strStrOr2;
                    }
                    java.lang.String asString2 = "";
                    if (strStrOr == null || strStrOr.isEmpty()) {
                        strStrOr = "";
                    }
                    java.util.ArrayList arrayList2 = new java.util.ArrayList();
                    if (!strStrOr.isEmpty()) {
                        java.lang.Object objNewInstance = cls3.newInstance();
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "contentType", 0);
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "contentValue", strStrOr);
                        arrayList2.add(objNewInstance);
                    }
                    java.lang.String strStrOr3 = strOr(asJsonObject, "feedId", "fid");
                    com.google.gson.JsonArray asJsonArray2 = (asJsonObject.has(str3) && asJsonObject.get(str3).isJsonArray()) ? asJsonObject.getAsJsonArray(str3) : null;
                    if (asJsonArray2 != null) {
                        java.util.Iterator<com.google.gson.JsonElement> it3 = asJsonArray2.iterator();
                        while (it3.hasNext()) {
                            com.google.gson.JsonElement next2 = it3.next();
                            java.lang.String str4 = str3;
                            if (next2.isJsonObject()) {
                                it = it3;
                                str = strValueOf;
                                asString = strOr(next2.getAsJsonObject(), "url", "picUrl", "originUrl", "id", "picId");
                            } else {
                                str = strValueOf;
                                it = it3;
                                asString = next2.isJsonPrimitive() ? next2.getAsString() : "";
                            }
                            if (asString != null && !asString.isEmpty()) {
                                java.lang.Object objNewInstance2 = cls3.newInstance();
                                java.lang.Class<?> cls4 = cls3;
                                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "contentType", 1);
                                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "contentValue", "");
                                if (asString.startsWith("http")) {
                                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "picUrl", asString);
                                } else {
                                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "picId", asString);
                                }
                                arrayList2.add(objNewInstance2);
                                cls3 = cls4;
                            }
                            it3 = it;
                            str3 = str4;
                            strValueOf = str;
                        }
                    }
                    java.lang.String str5 = str3;
                    java.lang.String str6 = strValueOf;
                    java.lang.Class<?> cls5 = cls3;
                    java.lang.Object objNewInstance3 = cls2.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance3, "feedsContents", arrayList2);
                    java.lang.Object objNewInstance4 = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "feedsMsg", objNewInstance3);
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "feedsId", strStrOr3);
                    if (asJsonObject.get("uin") != null) {
                        asString2 = asJsonObject.get("uin").getAsString();
                    }
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "fromUid", strOf(asString2));
                    int iFeedTimeOr = (int) feedTimeOr(asJsonObject, "publishTime", "publish_time", "time");
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "createTime", java.lang.Integer.valueOf(iFeedTimeOr));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "modifyTime", java.lang.Integer.valueOf(iFeedTimeOr));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "groupCode", java.lang.Long.valueOf(j));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance4, "setTop", java.lang.Integer.valueOf(intOr(asJsonObject, "pinned", "pinType", "pinn")));
                    arrayList.add(objNewInstance4);
                    str2 = str2;
                    it2 = it2;
                    cls3 = cls5;
                    str3 = str5;
                    strValueOf = str6;
                }
            }
            java.lang.String str7 = strValueOf;
            if (arrayList.isEmpty()) {
                if (bulletinCacheEntry != null) {
                    return bulletinCacheEntry.records;
                }
                return null;
            }
            sBulletinCache.put(str7, new com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry(arrayList, java.lang.System.currentTimeMillis()));
            com.tencent.qqlitepro.util.Log.i("去除数量限制: web 取回群全量公告 gc=" + j + " 条数=" + arrayList.size());
            return arrayList;
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: 构建全量记录失败 " + chain(thRethrow3));
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.util.ArrayList<java.lang.Object> cachedFullRecords(long j) {
        com.tencent.qqlitepro.http.QqKernel.BulletinCacheEntry bulletinCacheEntry = sBulletinCache.get(java.lang.String.valueOf(j));
        if (bulletinCacheEntry == null || java.lang.System.currentTimeMillis() - bulletinCacheEntry.atMs >= BULLETIN_CACHE_TTL_MS) {
            return null;
        }
        return bulletinCacheEntry.records;
    }

    public static void forceRefreshBulletins(long j) {
        if (j == 0) {
            return;
        }
        sBulletinCache.remove(java.lang.String.valueOf(j));
        scheduleAsyncBulletinDeliver(j);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void scheduleAsyncBulletinDeliver(long j) {
        if (sBulletinFetching.add(java.lang.Long.valueOf(j))) {
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            sBulletinDone.put(java.lang.Long.valueOf(j), countDownLatch);
            new java.lang.Thread(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda26(j, countDownLatch), "bulletin-web-loader").start();
        }
    }

    static /* synthetic */ void lambda$scheduleAsyncBulletinDeliver$14(long j, java.util.concurrent.CountDownLatch countDownLatch) {
        try {
            java.util.ArrayList<java.lang.Object> arrayListFullRecordsAny = fullRecordsAny(j);
            if (arrayListFullRecordsAny == null) {
                try {
                    java.lang.Thread.sleep(400L);
                } catch (java.lang.InterruptedException unused) {
                    java.lang.Thread.currentThread().interrupt();
                }
                arrayListFullRecordsAny = fullRecordsAny(j);
            }
            new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda13(j, arrayListFullRecordsAny));
        } catch (java.lang.Throwable thRethrow3) {
            try {
                com.tencent.qqlitepro.util.Log.w("去除数量限制: 异步拉取异常 " + chain(thRethrow3));
            } finally {
                sBulletinFetching.remove(java.lang.Long.valueOf(j));
                countDownLatch.countDown();
            }
        }
    }

    static /* synthetic */ void lambda$scheduleAsyncBulletinDeliver$13(long j, java.util.ArrayList arrayList) {
        try {
            deliverRecordsToUI(j, arrayList);
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: 异步 deliver 异常 " + chain(thRethrow3));
        }
    }

    public static java.util.ArrayList<java.lang.Object> awaitFullBulletins(long j, long j2) {
        java.util.ArrayList<java.lang.Object> arrayListCachedFullRecords = cachedFullRecords(j);
        if (arrayListCachedFullRecords != null) {
            return arrayListCachedFullRecords;
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.Long, java.util.concurrent.CountDownLatch> concurrentHashMap = sBulletinDone;
        java.util.concurrent.CountDownLatch countDownLatch = concurrentHashMap.get(java.lang.Long.valueOf(j));
        if (countDownLatch == null || countDownLatch.getCount() == 0) {
            scheduleAsyncBulletinDeliver(j);
            countDownLatch = concurrentHashMap.get(java.lang.Long.valueOf(j));
        }
        if (countDownLatch != null) {
            try {
                countDownLatch.await(j2, java.util.concurrent.TimeUnit.MILLISECONDS);
            } catch (java.lang.InterruptedException unused) {
                java.lang.Thread.currentThread().interrupt();
            }
        }
        return cachedFullRecords(j);
    }

    private static void deliverRecordsToUI(long j, java.util.ArrayList<java.lang.Object> arrayList) {
        if (arrayList != null) {
            try {
                if (arrayList.isEmpty()) {
                    return;
                }
                android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
                if (contextAppContext == null || com.tencent.qqlitepro.util.Config.bulletinAllEnabled(contextAppContext)) {
                    java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.GroupBulletin");
                    java.lang.Class<?> cls2 = cls("momoi.mod.qqpro.api.GroupBulletinApi");
                    java.lang.Object objNewInstance = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "feedsRecords", arrayList);
                    java.lang.Object staticObjectField = de.robv.android.xposed.XposedHelpers.getStaticObjectField(cls2, "INSTANCE");
                    java.lang.reflect.Method declaredMethod = cls2.getDeclaredMethod("flatten", cls);
                    declaredMethod.setAccessible(true);
                    java.lang.Object objInvoke = declaredMethod.invoke(staticObjectField, objNewInstance);
                    java.lang.reflect.Method declaredMethod2 = cls2.getDeclaredMethod("deliver", java.lang.Long.TYPE, java.util.List.class);
                    declaredMethod2.setAccessible(true);
                    try {
                        java.lang.Object staticObjectField2 = de.robv.android.xposed.XposedHelpers.getStaticObjectField(cls2, "pending");
                        java.lang.Object obj = staticObjectField2 instanceof java.util.Map ? ((java.util.Map) staticObjectField2).get(java.lang.Long.valueOf(j)) : null;
                        if ((obj instanceof java.util.List) && !((java.util.List) obj).isEmpty()) {
                            declaredMethod2.invoke(staticObjectField, java.lang.Long.valueOf(j), objInvoke);
                            com.tencent.qqlitepro.util.Log.i("去除数量限制: 异步注入全量公告 gc=" + j + " 条数=" + arrayList.size() + " (deliver)");
                            return;
                        }
                    } catch (java.lang.Throwable thRethrow3) {
                        com.tencent.qqlitepro.util.Log.w("去除数量限制: pending 读取失败 " + chain(thRethrow3));
                    }
                    java.util.List<java.lang.Object> list = sFetchCallbacks.get(java.lang.Long.valueOf(j));
                    if (list != null && !list.isEmpty()) {
                        java.util.Iterator<java.lang.Object> it = list.iterator();
                        while (it.hasNext()) {
                            try {
                                de.robv.android.xposed.XposedHelpers.callMethod(it.next(), "invoke", new java.lang.Object[]{objInvoke});
                            } catch (java.lang.Throwable th2) {
                                com.tencent.qqlitepro.util.Log.w("去除数量限制: 补投回调异常 " + chain(th2));
                            }
                        }
                        com.tencent.qqlitepro.util.Log.i("去除数量限制: 异步补投全量公告 gc=" + j + " 条数=" + arrayList.size() + " 回调数=" + list.size());
                        return;
                    }
                    declaredMethod2.invoke(staticObjectField, java.lang.Long.valueOf(j), objInvoke);
                    com.tencent.qqlitepro.util.Log.i("去除数量限制: 异步注入全量公告 gc=" + j + " 条数=" + arrayList.size());
                }
            } catch (java.lang.Throwable th3) {
                com.tencent.qqlitepro.util.Log.w("去除数量限制: 异步 deliver 反射失败 " + chain(th3));
            }
        }
    }

    private static final class BulletinCacheEntry {
        final long atMs;
        final java.util.ArrayList<java.lang.Object> records;

        BulletinCacheEntry(java.util.ArrayList<java.lang.Object> arrayList, long j) {
            this.records = arrayList;
            this.atMs = j;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class BulletinWaiter {
        volatile java.lang.Object change;
        final java.util.concurrent.CountDownLatch latch;
        volatile java.lang.Object listResult;
        volatile int richErr;
        volatile java.lang.String richUrl;



        private BulletinWaiter() {
            this.latch = new java.util.concurrent.CountDownLatch(1);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$1, reason: invalid class name */
    static class AnonymousClass1 extends android.util.LruCache<java.lang.String, android.graphics.Bitmap> {
        AnonymousClass1(int i) {
            super(i);
        }

        /* JADX INFO: Access modifiers changed from: protected */
        @Override // android.util.LruCache
        public int sizeOf(java.lang.String str, android.graphics.Bitmap bitmap) {
            if (bitmap == null) {
                return 0;
            }
            return bitmap.getByteCount();
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static android.graphics.Bitmap bulletinBitmapCached(java.lang.String str) {
        if (str == null || !str.startsWith("http")) {
            return null;
        }
        android.util.LruCache<java.lang.String, android.graphics.Bitmap> lruCache = sBulletinBitmapCache;
        android.graphics.Bitmap bitmap = lruCache.get(str);
        if (bitmap != null) {
            return bitmap;
        }
        android.graphics.Bitmap bitmapDownloadBulletinBitmap = downloadBulletinBitmap(str);
        if (bitmapDownloadBulletinBitmap != null) {
            lruCache.put(str, bitmapDownloadBulletinBitmap);
        }
        return bitmapDownloadBulletinBitmap;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void prefetchBulletinUrl(java.lang.String str, java.lang.String str2) {
        if (str2 == null || str2.isEmpty() || sBulletinBitmapCache.get(bulletinDirectUrl(str2)) != null) {
            return;
        }
        java.util.concurrent.atomic.AtomicInteger atomicInteger = sBulletinPrefetchRunning;
        if (atomicInteger.get() < 4 && sRichMediaPrefetching.add(str2)) {
            atomicInteger.incrementAndGet();
            new java.lang.Thread(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda12(str2, str), "bulletin-prefetch").start();
        }
    }

    static /* synthetic */ void lambda$prefetchBulletinUrl$15(java.lang.String str, java.lang.String str2) {
        try {
            java.lang.String strBulletinDirectUrl = bulletinDirectUrl(str);
            if (bulletinBitmapCached(strBulletinDirectUrl) != null) {
                sRichMediaUrlCache.put(str, strBulletinDirectUrl);
                sRichMediaPrefetching.remove(str);
                sBulletinPrefetchRunning.decrementAndGet();
                return;
            }
            java.lang.String strResolveBulletinPicUrl = resolveBulletinPicUrl(0L, str2, str, 3000L);
            if (strResolveBulletinPicUrl != null && strResolveBulletinPicUrl.startsWith("http") && !strResolveBulletinPicUrl.equals(strBulletinDirectUrl) && bulletinBitmapCached(strResolveBulletinPicUrl) != null) {
                sRichMediaUrlCache.put(str, strResolveBulletinPicUrl);
            }
            sRichMediaPrefetching.remove(str);
            sBulletinPrefetchRunning.decrementAndGet();
        } catch (java.lang.Throwable unused) {
        }
    }

    private static void ensureRichMediaListener() {
        if (sRichMediaListenerReady) {
            return;
        }
        try {
            java.lang.Object objKernelGroupApiService = kernelGroupApiService();
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupListener");
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda14());
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.api.IGroupService"), "m", cls);
            if (methodFindMethod != null) {
                methodFindMethod.setAccessible(true);
                methodFindMethod.invoke(objKernelGroupApiService, objNewProxyInstance);
                sRichMediaListenerReady = true;
            }
        } catch (java.lang.Throwable thRethrow3) {
            com.tencent.qqlitepro.util.Log.w("群公告: 富媒体监听注册失败 " + chain(thRethrow3));
        }
    }

    static /* synthetic */ java.lang.Object lambda$ensureRichMediaListener$16(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter;
        java.lang.Object obj2;
        try {
            if ("onGroupBulletinRichMediaDownloadComplete".equals(method.getName()) && objArr != null && objArr.length >= 1 && (obj2 = objArr[0]) != null) {
                java.lang.String strStrOf = strOf(fieldValue(obj2, "fileId"));
                int iIntOf = intOf(fieldValue(obj2, "errorCode"));
                java.lang.String strStrOf2 = strOf(fieldValue(obj2, "url"));
                com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiterRemove = sRichMediaWaiters.remove(strStrOf);
                if (bulletinWaiterRemove != null) {
                    bulletinWaiterRemove.richUrl = strStrOf2;
                    bulletinWaiterRemove.richErr = iIntOf;
                    bulletinWaiterRemove.latch.countDown();
                }
                if (iIntOf == 0 && !strStrOf2.isEmpty()) {
                    sRichMediaUrlCache.put(strStrOf, strStrOf2);
                }
            } else if ("onGetGroupBulletinListResult".equals(method.getName()) && objArr != null && objArr.length >= 3 && objArr[2] != null && (bulletinWaiter = sKernelListWaiters.get(java.lang.String.valueOf(objArr[0]))) != null) {
                bulletinWaiter.listResult = objArr[2];
                bulletinWaiter.latch.countDown();
            }
        } catch (java.lang.Throwable unused) {
        }
        java.lang.Class<?> returnType = method.getReturnType();
        if (returnType == java.lang.Boolean.TYPE) {
            return false;
        }
        return returnType.isPrimitive() ? 0 : null;
    }

    public static java.lang.String resolveBulletinPicUrl(long j, java.lang.String str, java.lang.String str2, long j2) {
        if (str2 != null) {
            try {
                if (!str2.isEmpty()) {
                    java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.String> concurrentHashMap = sRichMediaUrlCache;
                    java.lang.String str3 = concurrentHashMap.get(str2);
                    if (str3 != null && !str3.isEmpty()) {
                        return str3;
                    }
                    ensureRichMediaListener();
                    com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter = new com.tencent.qqlitepro.http.QqKernel.BulletinWaiter();
                    java.util.concurrent.ConcurrentHashMap<java.lang.String, com.tencent.qqlitepro.http.QqKernel.BulletinWaiter> concurrentHashMap2 = sRichMediaWaiters;
                    com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiterPutIfAbsent = concurrentHashMap2.putIfAbsent(str2, bulletinWaiter);
                    if (bulletinWaiterPutIfAbsent != null) {
                        bulletinWaiter = bulletinWaiterPutIfAbsent;
                    } else {
                        java.lang.Object objNativeGroupService = nativeGroupService(kernelGroupApiService());
                        java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.BulletinFeedsRichMediaDownloadReq");
                        java.lang.Object objNewInstance = cls.newInstance();
                        if (str == null) {
                            str = "";
                        }
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "feedsId", str);
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "fileId", str2);
                        de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "url", "");
                        java.lang.reflect.Method methodFindMethod = findMethod(objNativeGroupService.getClass(), "downloadGroupBulletinRichMedia", cls);
                        if (methodFindMethod == null) {
                            concurrentHashMap2.remove(str2);
                            return "";
                        }
                        methodFindMethod.setAccessible(true);
                        methodFindMethod.invoke(objNativeGroupService, objNewInstance);
                    }
                    bulletinWaiter.latch.await(j2, java.util.concurrent.TimeUnit.MILLISECONDS);
                    java.lang.String str4 = bulletinWaiter.richUrl;
                    if (str4 != null && !str4.isEmpty()) {
                        concurrentHashMap.putIfAbsent(str2, str4);
                        return str4;
                    }
                }
            } catch (java.lang.Throwable thRethrow3) {
                com.tencent.qqlitepro.util.Log.w("群公告: 富媒体图片解析失败 fileId=" + str2 + " " + chain(thRethrow3));
            }
        }
        return "";
    }

    private static boolean ensureGroupBulletinListenerRegistered() {
        try {
            java.lang.Object objKernelGroupApiService = kernelGroupApiService();
            if (objKernelGroupApiService == null) {
                return false;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupListener");
            java.lang.Object staticObjectField = de.robv.android.xposed.XposedHelpers.getStaticObjectField(cls("momoi.mod.qqpro.api.GroupBulletinApi$Listener"), "INSTANCE");
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.kernel.api.IGroupService"), "m", cls);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("群公告: IGroupService.m(IKernelGroupListener) 未找到");
                return false;
            }
            try {
                methodFindMethod.invoke(objKernelGroupApiService, staticObjectField);
            } catch (java.lang.Throwable thRethrow3) {
                com.tencent.qqlitepro.util.Log.w("群公告: 注册 QQMax 公告监听受限: " + chain(thRethrow3));
            }
            return true;
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("群公告: 确保公告监听失败 " + chain(th2));
            return false;
        }
    }

    /* JADX WARN: Code duplicated, block: B:24:0x007f  */
    /* JADX WARN: Code duplicated, block: B:26:0x0085  */
    /* JADX WARN: Code duplicated, block: B:29:0x0094 A[Catch: all -> 0x00de, TryCatch #4 {all -> 0x00de, blocks: (B:27:0x0087, B:29:0x0094, B:40:0x00c1, B:32:0x00a3, B:34:0x00aa, B:36:0x00b0, B:39:0x00b7, B:41:0x00c4), top: B:80:0x0087 }] */
    /* JADX WARN: Code duplicated, block: B:31:0x00a2  */
    /* JADX WARN: Code duplicated, block: B:32:0x00a3 A[Catch: all -> 0x00de, TryCatch #4 {all -> 0x00de, blocks: (B:27:0x0087, B:29:0x0094, B:40:0x00c1, B:32:0x00a3, B:34:0x00aa, B:36:0x00b0, B:39:0x00b7, B:41:0x00c4), top: B:80:0x0087 }] */
    /* JADX WARN: Code duplicated, block: B:47:0x012a A[Catch: all -> 0x0154, TryCatch #0 {all -> 0x0154, blocks: (B:45:0x00f4, B:47:0x012a, B:49:0x0138, B:55:0x0146, B:52:0x0140), top: B:72:0x00f4 }] */
    /* JADX WARN: Code duplicated, block: B:55:0x0146 A[Catch: all -> 0x0154, TRY_LEAVE, TryCatch #0 {all -> 0x0154, blocks: (B:45:0x00f4, B:47:0x012a, B:49:0x0138, B:55:0x0146, B:52:0x0140), top: B:72:0x00f4 }] */
    /* JADX WARN: Code duplicated, block: B:61:0x0175 A[Catch: all -> 0x019c, TryCatch #3 {all -> 0x019c, blocks: (B:59:0x016a, B:61:0x0175, B:63:0x0183, B:66:0x018b), top: B:78:0x016a }] */
    /* JADX WARN: Code duplicated, block: B:92:0x0143 A[SYNTHETIC] */
    public static void registerGlobalBulletinListener() {
        if (sGlobalBulletinInitDone) {
            return;
        }
        int hooked = 0;
        try {
            java.lang.String[] names = {"onGetGroupBulletinListResult", "onGroupBulletinChange", "onGroupBulletinRemindNotify"};
            for (java.lang.reflect.Method m : cls("momoi.mod.qqpro.api.GroupBulletinApi$Listener").getDeclaredMethods()) {
                for (java.lang.String name : names) {
                    if (name.equals(m.getName())) {
                        de.robv.android.xposed.XposedBridge.hookMethod(m, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass2());
                        hooked++;
                        break;
                    }
                }
            }
            com.tencent.qqlitepro.util.Log.i("去除数量限制: 已 hook " + hooked + " 个公告监听回调");
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: hook 安装失败 " + chain(th));
        }
        if (hooked == 0) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: 公告监听回调未挂载，等待下次重试");
            return;
        }
        sGlobalBulletinInitDone = true;

        // 1) hook GroupBulletinApi 中按时间戳拉取的 fetch 方法
        int fetchHooked = 0;
        try {
            for (java.lang.reflect.Method m : cls("momoi.mod.qqpro.api.GroupBulletinApi").getDeclaredMethods()) {
                if (!"fetch".equals(m.getName())) {
                    continue;
                }
                java.lang.Class<?>[] parameterTypes = m.getParameterTypes();
                if (parameterTypes.length >= 1
                        && (parameterTypes[0] == java.lang.Long.TYPE || parameterTypes[0] == java.lang.Long.class)) {
                    de.robv.android.xposed.XposedBridge.hookMethod(m, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass3());
                    fetchHooked++;
                }
            }
            com.tencent.qqlitepro.util.Log.i("去除数量限制: 已 hook fetch 预取 " + fetchHooked + " 个方法");
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("去除数量限制: hook fetch 预取失败 " + chain(th2));
        }

        // 2) hook GroupBulletinApi$Item 的 flatten，过滤空图片
        try {
            java.lang.Class<?> apiCls = cls("momoi.mod.qqpro.api.GroupBulletinApi");
            java.lang.reflect.Constructor<?> itemCtor = cls("momoi.mod.qqpro.api.GroupBulletinApi$Item")
                    .getDeclaredConstructor(java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE,
                            java.lang.Boolean.TYPE, java.lang.String.class, java.util.List.class);
            itemCtor.setAccessible(true);
            for (java.lang.reflect.Method m : apiCls.getDeclaredMethods()) {
                if ("flatten".equals(m.getName()) && m.getParameterTypes().length == 1) {
                    de.robv.android.xposed.XposedBridge.hookMethod(m, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass4(itemCtor));
                    com.tencent.qqlitepro.util.Log.i("群公告: 已 hook flatten 过滤空图片");
                    break;
                }
            }
        } catch (java.lang.Throwable th3) {
            com.tencent.qqlitepro.util.Log.w("群公告: flatten hook 安装失败 " + chain(th3));
        }

        // 3) hook downloadImage 增强下载
        try {
            for (java.lang.reflect.Method m : cls("momoi.mod.qqpro.api.GroupBulletinApi").getDeclaredMethods()) {
                if ("downloadImage".equals(m.getName()) && m.getParameterTypes().length == 2) {
                    de.robv.android.xposed.XposedBridge.hookMethod(m, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass5());
                    com.tencent.qqlitepro.util.Log.i("群公告: 已 hook downloadImage 增强下载");
                    return;
                }
            }
        } catch (java.lang.Throwable th4) {
            com.tencent.qqlitepro.util.Log.w("群公告: downloadImage hook 安装失败 " + chain(th4));
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$2, reason: invalid class name */
    static class AnonymousClass2 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass2() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) throws java.lang.Throwable {
            com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter;
            java.lang.Object obj;
            java.lang.Object obj2;
            try {
                java.lang.Object[] objArr = methodHookParam.args;
                if (objArr != null && objArr.length >= 1) {
                    boolean z = false;
                    java.lang.Object obj3 = objArr[0];
                    long jLongValue = obj3 instanceof java.lang.Number ? ((java.lang.Number) obj3).longValue() : 0L;
                    java.lang.String name = methodHookParam.method.getName();
                    boolean z2 = "onGroupBulletinChange".equals(name) && objArr.length >= 2;
                    if ("onGetGroupBulletinListResult".equals(name) && objArr.length >= 3) {
                        z = true;
                    }
                    com.tencent.qqlitepro.util.Log.i("去除数量限制: 回调 " + name + " gc=" + jLongValue + " args=" + objArr.length);
                    if (z2 && (obj2 = objArr[1]) != null) {
                        com.tencent.qqlitepro.util.Log.i("群公告: onGroupBulletinChange gc=" + jLongValue + " feedsRecords=" + com.tencent.qqlitepro.http.QqKernel.colSize(com.tencent.qqlitepro.http.QqKernel.fieldValue(obj2, "feedsRecords")));
                        /* 诊断：把第一条公告的正文原文（含转义）打出来，定位 "&" 从哪来 */
                        com.tencent.qqlitepro.http.QqKernel.dumpFirstBulletinRaw(obj2);
                        android.content.Context contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext();
                        if (contextAppContext != null && com.tencent.qqlitepro.util.Config.bulletinAllEnabled(contextAppContext)) {
                            java.util.ArrayList<java.lang.Object> arrayListCachedFullRecords = com.tencent.qqlitepro.http.QqKernel.cachedFullRecords(jLongValue);
                            if (arrayListCachedFullRecords == null && android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
                                arrayListCachedFullRecords = com.tencent.qqlitepro.http.QqKernel.awaitFullBulletins(jLongValue, com.tencent.qqlitepro.http.QqKernel.GROUP_LIST_TIMEOUT_MS);
                            }
                            if (arrayListCachedFullRecords != null) {
                                de.robv.android.xposed.XposedHelpers.setObjectField(objArr[1], "feedsRecords", arrayListCachedFullRecords);
                            } else {
                                com.tencent.qqlitepro.http.QqKernel.scheduleAsyncBulletinDeliver(jLongValue);
                            }
                        }
                    }
                    if (z && (obj = objArr[2]) != null) {
                        com.tencent.qqlitepro.util.Log.i("群公告: onGetGroupBulletinListResult gc=" + jLongValue + " feeds=" + com.tencent.qqlitepro.http.QqKernel.colSize(com.tencent.qqlitepro.http.QqKernel.fieldValue(obj, "feeds")));
                        android.content.Context contextAppContext2 = com.tencent.qqlitepro.cache.MsgCache.appContext();
                        if (contextAppContext2 != null && com.tencent.qqlitepro.util.Config.bulletinAllEnabled(contextAppContext2)) {
                            try {
                                com.tencent.qqlitepro.http.QqKernel.deliverAllBulletins(objArr[2]);
                            } catch (java.lang.Throwable thRethrow4) {
                                com.tencent.qqlitepro.util.Log.w("去除数量限制: 注入全量公告异常 " + thRethrow4);
                            }
                        }
                    }
                    if (z2 && objArr[1] != null && (bulletinWaiter = (com.tencent.qqlitepro.http.QqKernel.BulletinWaiter) com.tencent.qqlitepro.http.QqKernel.sWaiters.get(java.lang.String.valueOf(jLongValue))) != null) {
                        bulletinWaiter.change = objArr[1];
                        bulletinWaiter.latch.countDown();
                    }
                    if (!z || objArr[2] == null) {
                        return;
                    }
                    com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter2 = (com.tencent.qqlitepro.http.QqKernel.BulletinWaiter) com.tencent.qqlitepro.http.QqKernel.sWaiters.get(java.lang.String.valueOf(jLongValue));
                    if (bulletinWaiter2 != null) {
                        bulletinWaiter2.listResult = objArr[2];
                        bulletinWaiter2.latch.countDown();
                    }
                    com.tencent.qqlitepro.http.QqKernel.BulletinWaiter bulletinWaiter3 = (com.tencent.qqlitepro.http.QqKernel.BulletinWaiter) com.tencent.qqlitepro.http.QqKernel.sKernelListWaiters.get(java.lang.String.valueOf(jLongValue));
                    if (bulletinWaiter3 != null) {
                        bulletinWaiter3.listResult = objArr[2];
                        bulletinWaiter3.latch.countDown();
                    }
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$3, reason: invalid class name */
    static class AnonymousClass3 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass3() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) throws java.lang.Throwable {
            android.content.Context contextAppContext;
            try {
                java.lang.Object obj = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
                long jLongValue = obj instanceof java.lang.Number ? ((java.lang.Number) obj).longValue() : 0L;
                if (jLongValue == 0 || (contextAppContext = com.tencent.qqlitepro.cache.MsgCache.appContext()) == null || !com.tencent.qqlitepro.util.Config.bulletinAllEnabled(contextAppContext)) {
                    return;
                }
                com.tencent.qqlitepro.http.QqKernel.forceRefreshBulletins(jLongValue);
            } catch (java.lang.Throwable unused) {
            }
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) throws java.lang.Throwable {
            try {
                java.lang.Object obj = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
                long jLongValue = obj instanceof java.lang.Number ? ((java.lang.Number) obj).longValue() : 0L;
                if (jLongValue == 0) {
                    return;
                }
                java.lang.Object staticObjectField = de.robv.android.xposed.XposedHelpers.getStaticObjectField(com.tencent.qqlitepro.http.QqKernel.cls("momoi.mod.qqpro.api.GroupBulletinApi"), "pending");
                if (staticObjectField instanceof java.util.Map) {
                    java.lang.Object obj2 = ((java.util.Map) staticObjectField).get(java.lang.Long.valueOf(jLongValue));
                    if (!(obj2 instanceof java.util.List) || ((java.util.List) obj2).isEmpty()) {
                        return;
                    }
                    com.tencent.qqlitepro.http.QqKernel.sFetchCallbacks.put(java.lang.Long.valueOf(jLongValue), new java.util.ArrayList((java.util.List) obj2));
                }
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$4, reason: invalid class name */
    static class AnonymousClass4 extends de.robv.android.xposed.XC_MethodHook {
        final /* synthetic */ java.lang.reflect.Constructor val$itemCtor;

        AnonymousClass4(java.lang.reflect.Constructor constructor) {
            this.val$itemCtor = constructor;
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object result = methodHookParam.getResult();
                if (result instanceof java.util.List) {
                    java.util.List list = (java.util.List) result;
                    /* 诊断：打印第一条公告的原始 getText()，定位 '&' 从哪来 */
                    try {
                        if (!list.isEmpty() && list.get(0) != null) {
                            java.lang.Object t0 = de.robv.android.xposed.XposedHelpers
                                    .callMethod(list.get(0), "getText", new java.lang.Object[0]);
                            if (t0 instanceof String) {
                                String raw = (String) t0;
                                com.tencent.qqlitepro.util.Log.i(
                                        "群公告 getText 原文(转义): "
                                                + com.tencent.qqlitepro.http.QqKernel
                                                .escapeForLogPublic(raw));
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                    java.util.ArrayList arrayList = new java.util.ArrayList(list.size());
                    boolean z = false;
                    for (java.lang.Object obj : list) {
                        java.lang.Object objCallMethod = de.robv.android.xposed.XposedHelpers.callMethod(obj, "getImages", new java.lang.Object[0]);
                        java.util.List list2 = objCallMethod instanceof java.util.List ? (java.util.List) objCallMethod : null;
                        if (list2 == null || list2.isEmpty()) {
                            arrayList.add(obj);
                        } else {
                            java.util.ArrayList arrayList2 = new java.util.ArrayList(list2.size());
                            for (java.lang.Object obj2 : list2) {
                                java.lang.String strStrOf = com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj2, "getUrl", new java.lang.Object[0]));
                                java.lang.String strStrOf2 = com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj2, "getFileId", new java.lang.Object[0]));
                                boolean zStartsWith = strStrOf.startsWith("http");
                                if (zStartsWith || !strStrOf2.isEmpty() || !strStrOf.isEmpty()) {
                                    arrayList2.add(obj2);
                                }
                                if (!zStartsWith) {
                                    if (!strStrOf2.isEmpty()) {
                                        strStrOf = strStrOf2;
                                    }
                                    if (!strStrOf.isEmpty()) {
                                        com.tencent.qqlitepro.http.QqKernel.prefetchBulletinUrl(com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj2, "getFeedsId", new java.lang.Object[0])), strStrOf);
                                    }
                                }
                            }
                            if (arrayList2.size() == list2.size()) {
                                arrayList.add(obj);
                            } else {
                                arrayList.add(this.val$itemCtor.newInstance(de.robv.android.xposed.XposedHelpers.callMethod(obj, "getFeedId", new java.lang.Object[0]), de.robv.android.xposed.XposedHelpers.callMethod(obj, "getFromUid", new java.lang.Object[0]), de.robv.android.xposed.XposedHelpers.callMethod(obj, "getTime", new java.lang.Object[0]), de.robv.android.xposed.XposedHelpers.callMethod(obj, "getPinned", new java.lang.Object[0]), de.robv.android.xposed.XposedHelpers.callMethod(obj, "getText", new java.lang.Object[0]), arrayList2));
                                z = true;
                            }
                        }
                    }
                    if (z) {
                        list.clear();
                        list.addAll(arrayList);
                        com.tencent.qqlitepro.util.Log.i("群公告: flatten 已过滤空 url 图片入口");
                    }
                }
            } catch (java.lang.Throwable thRethrow4) {
                com.tencent.qqlitepro.util.Log.w("群公告: flatten 图片过滤异常 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow4));
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$5, reason: invalid class name */
    static class AnonymousClass5 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass5() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object obj = methodHookParam.args[0];
                java.lang.Object obj2 = methodHookParam.args[1];
                java.lang.String strStrOf = com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj, "getUrl", new java.lang.Object[0]));
                java.lang.String strStrOf2 = com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj, "getFileId", new java.lang.Object[0]));
                java.lang.String strStrOf3 = com.tencent.qqlitepro.http.QqKernel.strOf(de.robv.android.xposed.XposedHelpers.callMethod(obj, "getFeedsId", new java.lang.Object[0]));
                android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
                methodHookParam.setResult((java.lang.Object) null);
                new java.lang.Thread(new com.tencent.qqlitepro.http.QqKernel$5$$ExternalSyntheticLambda1(strStrOf, strStrOf2, strStrOf3, handler, obj2), "bulletin-img").start();
            } catch (java.lang.Throwable thRethrow4) {
                com.tencent.qqlitepro.util.Log.w("群公告: 接管图片下载异常 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow4));
            }
        }

        static /* synthetic */ void lambda$beforeHookedMethod$1(java.lang.String str, java.lang.String str2, java.lang.String str3, android.os.Handler handler, java.lang.Object obj) {
            java.lang.String str4;
            java.lang.String strResolveBulletinPicUrl;
            java.lang.String str5;
            java.lang.String strBulletinDirectUrl = str.startsWith("http") ? str : "";
            if (strBulletinDirectUrl.isEmpty() && (str5 = (java.lang.String) com.tencent.qqlitepro.http.QqKernel.sRichMediaUrlCache.get(str2)) != null && str5.startsWith("http")) {
                strBulletinDirectUrl = str5;
            }
            if (strBulletinDirectUrl.isEmpty()) {
                strBulletinDirectUrl = com.tencent.qqlitepro.http.QqKernel.bulletinDirectUrl(!str.isEmpty() ? str : str2);
            }
            android.graphics.Bitmap bitmapBulletinBitmapCached = com.tencent.qqlitepro.http.QqKernel.bulletinBitmapCached(strBulletinDirectUrl);
            if (bitmapBulletinBitmapCached != null || str2.isEmpty() || (strResolveBulletinPicUrl = com.tencent.qqlitepro.http.QqKernel.resolveBulletinPicUrl(0L, str3, str2, 3000L)) == null || !strResolveBulletinPicUrl.startsWith("http") || strResolveBulletinPicUrl.equals(strBulletinDirectUrl) || (bitmapBulletinBitmapCached = com.tencent.qqlitepro.http.QqKernel.bulletinBitmapCached(strResolveBulletinPicUrl)) == null) {
                str4 = strBulletinDirectUrl;
            } else {
                com.tencent.qqlitepro.http.QqKernel.sRichMediaUrlCache.put(str2, strResolveBulletinPicUrl);
                str4 = strResolveBulletinPicUrl;
            }
            handler.post(new com.tencent.qqlitepro.http.QqKernel$5$$ExternalSyntheticLambda0(obj, bitmapBulletinBitmapCached, str, str2, str4));
        }

        static /* synthetic */ void lambda$beforeHookedMethod$0(java.lang.Object obj, android.graphics.Bitmap bitmap, java.lang.String str, java.lang.String str2, java.lang.String str3) {
            try {
                com.tencent.qqlitepro.http.QqKernel.invokeBulletinCallback(obj, bitmap);
                java.lang.StringBuilder sb = new java.lang.StringBuilder("群公告: 图片");
                sb.append(bitmap != null ? "下载成功" : "下载失败");
                sb.append(" url=");
                sb.append(str);
                sb.append(" fid=");
                sb.append(str2);
                sb.append(" -> ");
                sb.append(str3);
                com.tencent.qqlitepro.util.Log.i(sb.toString());
            } catch (java.lang.Throwable thRethrow4) {
                com.tencent.qqlitepro.util.Log.w("群公告: 图片回调异常 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow4));
            }
        }
    }

    private static android.graphics.Bitmap downloadBulletinBitmap(java.lang.String str) {
        java.io.InputStream inputStream;
        java.net.HttpURLConnection httpURLConnection;
        try {
            if (str.contains("/gdynamic/") && !str.matches(".*\\/\\d+$")) {
                str = str + "/0";
            }
            httpURLConnection = (java.net.HttpURLConnection) new java.net.URL(str).openConnection();
            try {
                httpURLConnection.setRequestMethod("GET");
                httpURLConnection.setConnectTimeout(com.tencent.qqlitepro.plugin.PluginEngine.LOG_MAX);
                httpURLConnection.setReadTimeout(12000);
                httpURLConnection.setInstanceFollowRedirects(true);
                httpURLConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");
                httpURLConnection.setRequestProperty("Referer", "https://web.qun.qq.com/");
                httpURLConnection.setRequestProperty("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8");
                int responseCode = httpURLConnection.getResponseCode();
                if (responseCode != 200) {
                    com.tencent.qqlitepro.util.Log.w("群公告: 图片 http=" + responseCode + " url=" + str);
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                    return null;
                }
                java.io.InputStream inputStream2 = httpURLConnection.getInputStream();
                try {
                    android.graphics.Bitmap bitmapDecodeStream = android.graphics.BitmapFactory.decodeStream(inputStream2);
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                    if (httpURLConnection != null) {
                        httpURLConnection.disconnect();
                    }
                    return bitmapDecodeStream;
                } catch (java.lang.Throwable thRethrow4) {
                    inputStream = inputStream2;
                    try {
                        com.tencent.qqlitepro.util.Log.w("群公告: 图片下载异常 " + chain(thRethrow4));
                        return null;
                    } finally {
                        if (inputStream != null) {
                            try {
                                inputStream.close();
                            } catch (java.lang.Throwable unused2) {
                            }
                        }
                        if (httpURLConnection != null) {
                            httpURLConnection.disconnect();
                        }
                    }
                }
            } catch (java.lang.Throwable th2) {
                java.lang.Throwable thRethrow5 = th2;
                inputStream = null;
            }
        } catch (java.lang.Throwable th3) {
            java.lang.Throwable thRethrow6 = th3;
            inputStream = null;
            httpURLConnection = null;
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.String bulletinDirectUrl(java.lang.String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        if (str.startsWith("http")) {
            return str;
        }
        if (str.startsWith("/")) {
            return "https://web.qun.qq.com" + str;
        }
        return "http://gdynamic.qpic.cn/gdynamic/" + str + "/0";
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void invokeBulletinCallback(java.lang.Object obj, java.lang.Object obj2) throws java.lang.Throwable {
        java.lang.reflect.Method declaredMethod;
        java.lang.Class<?> superclass = obj.getClass();
        while (true) {
            if (superclass == null || superclass == java.lang.Object.class) {
                declaredMethod = null;
                break;
            } else {
                try {
                    declaredMethod = superclass.getDeclaredMethod("invoke", java.lang.Object.class);
                    break;
                } catch (java.lang.Throwable unused) {
                    superclass = superclass.getSuperclass();
                }
            }
        }
        if (declaredMethod == null) {
            com.tencent.qqlitepro.util.Log.w("群公告: 图片回调 invoke 未找到 " + obj.getClass().getName());
        } else {
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(obj, obj2);
        }
    }

    public static void installTempChatForceShowHook() {
        if (sTempChatShowHookInstalled) {
            return;
        }
        loadTempChatKnown();
        int iHookTempChatRecv = 0;
        for (java.lang.String str : TEMP_CHAT_LISTENERS) {
            iHookTempChatRecv = iHookTempChatRecv + hookTempChatRecv(str, "onRecvMsg") + hookTempChatRecv(str, "onMsgInfoListAdd");
        }
        /*
         * 只安装「数据获取 + 行为放行」相关 hook。
         *
         * 已移除（属于列表渲染，改由插件负责）：
         *   installTempChatListInjectHook()   主列表注入
         *   installTempChatRenderFixHook()    渲染修正
         *   installTempChatRenderDedupHook()  渲染去重
         *   installTempChatManualDeleteHook() 卡片长按删除
         *
         * 保留（与渲染无关，属于临时会话的基础能力）：
         *   hookTempChatRecv      收消息时登记临时会话
         *   hookTempChatInfo      切会话/刷新时捕获会话信息
         *   installTempChatFriendBypassHook  让宿主把临时会话当"可聊对象"
         *   installTempChatSendBypassHook    允许向临时会话发消息
         *   installTempChatReadOnOpenHook    进入会话清未读
         */
        int iHookTempChatInfo = iHookTempChatRecv
                + hookTempChatInfo("com.tencent.qqnt.chats.main.vm.datasource.PlatformRecentContactsDataSource")
                + hookTempChatInfo("com.tencent.qqnt.watch.chat.refresh.RefreshHelper")
                + installTempChatFriendBypassHook()
                + installTempChatSendBypassHook()
                + installTempChatReadOnOpenHook();
        if (iHookTempChatInfo > 0) {
            sTempChatShowHookInstalled = true;
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 数据层 hook 安装 " + iHookTempChatInfo
                + " 个（消息回调/数据源捕获/好友校验/发送放行/清未读）· 卡片渲染已交由插件");
        scheduleTempChatRestore();
    }


    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$6, reason: invalid class name */
    static class AnonymousClass6 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass6() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            com.tencent.qqlitepro.http.QqKernel.noteTempChatDatasource(methodHookParam.thisObject);
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$7, reason: invalid class name */
    static class AnonymousClass7 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass7() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            com.tencent.qqlitepro.http.QqKernel.noteTempChatDatasource(methodHookParam.thisObject);
        }
    }

    private static int installTempChatFriendBypassHook() {
        int i = 0;
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.watch.contact.api.impl.ContactRuntimeServiceImpl"), "isFriend", java.lang.String.class);
            if (methodFindMethod != null) {
                de.robv.android.xposed.XposedBridge.hookMethod(methodFindMethod, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass8());
                i = 1;
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 安装好友校验放行 hook 失败 " + chain(thRethrow6));
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 好友校验放行 hook 安装 " + i + " 个");
        return i;
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$8, reason: invalid class name */
    static class AnonymousClass8 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass8() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            if (methodHookParam.args == null || methodHookParam.args.length <= 0 || !com.tencent.qqlitepro.http.QqKernel.isKnownTempChatPeer(methodHookParam.args[0])) {
                return;
            }
            methodHookParam.setResult(java.lang.Boolean.TRUE);
        }
    }

    private static int installTempChatSendBypassHook() {
        java.lang.Class<?> clsClsQuiet = clsQuiet("com.tencent.qqnt.kernel.api.impl.MsgService");
        if (clsClsQuiet == null) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 未找到内核 MsgService，跳过发送放行");
            return 0;
        }
        int i = 0;
        for (java.lang.reflect.Method method : clsClsQuiet.getDeclaredMethods()) {
            java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
            if ("sendMsg".equals(method.getName()) && parameterTypes.length == 5 && parameterTypes[0] == java.lang.Long.TYPE && parameterTypes[1].getName().endsWith(".Contact")) {
                de.robv.android.xposed.XposedBridge.hookMethod(method, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass9());
                i++;
            }
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 发送放行 hook 安装 " + i + " 个");
        return i;
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$9, reason: invalid class name */
    static class AnonymousClass9 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass9() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object obj = methodHookParam.args[1];
                if (obj != null && com.tencent.qqlitepro.http.QqKernel.isKnownTempChatPeer(com.tencent.qqlitepro.http.QqKernel.fieldValue(obj, "peerUid")) && com.tencent.qqlitepro.http.QqKernel.intOf(com.tencent.qqlitepro.http.QqKernel.fieldValue(obj, "chatType")) == 1) {
                    de.robv.android.xposed.XposedHelpers.setIntField(obj, "chatType", 100);
                    if (methodHookParam.args.length > 4 && methodHookParam.args[4] != null) {
                        methodHookParam.args[4] = com.tencent.qqlitepro.http.QqKernel.wrapTempChatSendCallback(methodHookParam.args[4]);
                    }
                    com.tencent.qqlitepro.util.Log.i("临时会话: 发送放行 peerUid=" + com.tencent.qqlitepro.http.QqKernel.strOf(com.tencent.qqlitepro.http.QqKernel.fieldValue(obj, "peerUid")) + " chatType 1->100");
                }
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 发送放行失败 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow6));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static java.lang.Object wrapTempChatSendCallback(java.lang.Object obj) {
        try {
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            if (cls != null && cls.isInstance(obj)) {
                return java.lang.reflect.Proxy.newProxyInstance(obj.getClass().getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda33(obj));
            }
            return obj;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 包装发送回调失败 " + chain(thRethrow6));
            return obj;
        }
    }

    static /* synthetic */ java.lang.Object lambda$wrapTempChatSendCallback$17(java.lang.Object obj, java.lang.Object obj2, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        try {
            if ("onResult".equals(method.getName()) && objArr != null && objArr.length > 0) {
                java.lang.Object obj3 = objArr[0];
                if ((obj3 instanceof java.lang.Integer) && ((java.lang.Integer) obj3).intValue() != 0) {
                    showTempChatSendFailToast();
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        try {
            return method.invoke(obj, objArr);
        } catch (java.lang.reflect.InvocationTargetException e) {
            if (e.getCause() != null) {
                throw e.getCause();
            }
            throw e;
        }
    }

    private static void showTempChatSendFailToast() {
        android.content.Context contextAppContext = appContext();
        if (contextAppContext == null) {
            return;
        }
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda11(contextAppContext));
    }

    static /* synthetic */ void lambda$showTempChatSendFailToast$18(android.content.Context context) {
        try {
            java.lang.Class<?> clsClsQuiet = clsQuiet("com.tencent.qqnt.watch.ui.componet.toast.WatchToast");
            if (clsClsQuiet == null) {
                return;
            }
            java.lang.Object objInvoke = clsClsQuiet.getMethod("g", android.content.Context.class, java.lang.Integer.TYPE, java.lang.CharSequence.class, java.lang.Integer.TYPE).invoke(null, context, 1, "需在移动端主动发起临时会话", 0);
            if (objInvoke != null) {
                objInvoke.getClass().getMethod("l", new java.lang.Class[0]).invoke(objInvoke, new java.lang.Object[0]);
            }
            com.tencent.qqlitepro.util.Log.i("临时会话: 已提示「需在移动端主动发起临时会话」(原生 Toast)");
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 原生 Toast 提示失败 " + chain(thRethrow6));
        }
    }

    /**
     * 进入会话即清未读（跨入口统一）。
     *
     * 问题：markTempChatRead 原先只在"模块自绘卡被点击"时调用。
     * 但临时卡现在是宿主原生渲染的，点击走宿主逻辑 → 未读表永远不清。
     *
     * 解决：hook 宿主打开聊天的统一入口 navigateToAIOActivity，
     * 只要会话被打开就按 uid 清掉临时会话未读。
     */
    private static int installTempChatReadOnOpenHook() {
        int hooked = 0;
        /*
         * 只 hook **实现类**。
         *
         * 原来这里还列了接口 IAIOStarterApi，但接口方法是 abstract，
         * XposedBridge.hookMethod 会抛：
         *   IllegalArgumentException: Cannot hook abstract methods:
         *   public abstract void ...IAIOStarterApi.navigateToAIOActivity(...)
         * 每次启动都刷一条 W 日志，看起来像功能坏了，其实实现类那条已经成功
         * （日志「已 hook ...AIOStarterApiNtImpl 的 navigateToAIOActivity × 2」）。
         */
        String[] targets = new String[]{
                "com.tencent.qqnt.aio.adapter.api.impl.AIOStarterApiNtImpl"
        };
        for (String clsName : targets) {
            hooked += hookAioOpenForClass(clsName);
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 进入清未读 hook 安装 " + hooked + " 个");
        return hooked;
    }

    /** 对单个类/接口 hook navigateToAIOActivity */
    private static int hookAioOpenForClass(String clsName) {
        int hooked = 0;
        try {
            Class<?> clsImpl = clsQuiet(clsName);
            if (clsImpl != null) {
                for (java.lang.reflect.Method m : clsImpl.getDeclaredMethods()) {
                    if (!"navigateToAIOActivity".equals(m.getName())) {
                        continue;
                    }
                    if (java.lang.reflect.Modifier.isAbstract(m.getModifiers())) {
                        continue;   /* 接口/抽象方法不可 hook */
                    }
                    m.setAccessible(true);
                    de.robv.android.xposed.XposedBridge.hookMethod(m,
                            new de.robv.android.xposed.XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param) {
                                    try {
                                        if (param.args == null) {
                                            return;
                                        }
                                        java.util.ArrayList<String> cands =
                                                new java.util.ArrayList<>();
                                        for (Object a : param.args) {
                                            if (a == null) {
                                                continue;
                                            }
                                            if (a instanceof String) {
                                                String v = ((String) a).trim();
                                                if (!v.isEmpty()) {
                                                    cands.add(v);
                                                }
                                            } else if (a instanceof Number) {
                                                long v = ((Number) a).longValue();
                                                if (v > 0) {
                                                    cands.add(String.valueOf(v));
                                                }
                                            }
                                        }
                                        for (String c : cands) {
                                            String hit = matchTempChatUid(c);
                                            if (hit != null) {
                                                markTempChatRead(hit);
                                                com.tencent.qqlitepro.util.Log.i(
                                                        "临时会话: 进入会话自动清未读 uid=" + hit
                                                                + " (from " + c + ")");
                                                break;
                                            }
                                        }
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
                    hooked++;
                }
            }
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 进入清未读 hook(" + clsName
                    + ") 失败 " + chain(t));
        }
        if (hooked > 0) {
            com.tencent.qqlitepro.util.Log.i("临时会话: 已 hook " + clsName
                    + " 的 navigateToAIOActivity × " + hooked);
        }
        return hooked;
    }

    /**
     * 把任意标识（uid / uin / contactId）解析成临时会话表的 key。
     */
    private static String matchTempChatUid(String cand) {
        if (cand == null || cand.isEmpty()) {
            return null;
        }
        try {
            if (sTempChatKnown.containsKey(cand)) {
                return cand;
            }
            String norm = normPeerUid(cand);
            if (norm != null && sTempChatKnown.containsKey(norm)) {
                return norm;
            }
            long wantUin = -1L;
            try {
                wantUin = java.lang.Long.parseLong(cand);
            } catch (Throwable ignored) {
            }
            if (wantUin > 0) {
                for (java.util.Map.Entry<java.lang.String, java.lang.Object[]> e
                        : sTempChatKnown.entrySet()) {
                    java.lang.Object[] v = e.getValue();
                    if (v == null) {
                        continue;
                    }
                    if (longOf(v[0]) == wantUin) {
                        return e.getKey();
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }


    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$10, reason: invalid class name */
    static class AnonymousClass10 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass10() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                java.lang.Object objFieldValue = com.tencent.qqlitepro.http.QqKernel.fieldValue(methodHookParam.args[0], "item");
                java.lang.String strStrOf = com.tencent.qqlitepro.http.QqKernel.strOf(com.tencent.qqlitepro.http.QqKernel.fieldValue(objFieldValue, "chatUid"));
                if (strStrOf.isEmpty()) {
                    strStrOf = com.tencent.qqlitepro.http.QqKernel.strOf(com.tencent.qqlitepro.http.QqKernel.fieldValue(com.tencent.qqlitepro.http.QqKernel.fieldValue(objFieldValue, "originData"), "peerUid"));
                }
                com.tencent.qqlitepro.http.QqKernel.forgetTempChat(strStrOf);
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 手动删除处理失败 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow6));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void forgetTempChat(java.lang.String str) {
        if (str == null || str.isEmpty()) {
            return;
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap = sTempChatKnown;
        if (concurrentHashMap.remove(str.trim()) == null) {
            return;
        }
        sTempChatPending.remove(str.trim());
        saveTempChatKnown();
        com.tencent.qqlitepro.util.Log.i("临时会话: 手动删除卡片 peerUid=" + str + " 剩余登记=" + concurrentHashMap.size());
    }

    public static boolean isKnownTempChatPeer(java.lang.Object obj) {
        return tempChatKnownEntry(obj) != null;
    }

    public static java.lang.Object[] tempChatKnownEntry(java.lang.Object obj) {
        if (!(obj instanceof java.lang.String)) {
            return null;
        }
        java.lang.String strTrim = ((java.lang.String) obj).trim();
        if (strTrim.isEmpty()) {
            return null;
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap = sTempChatKnown;
        java.lang.Object[] objArr = concurrentHashMap.get(strTrim);
        if (objArr != null) {
            return objArr;
        }
        java.lang.String strNormPeerUid = normPeerUid(strTrim);
        for (java.util.Map.Entry<java.lang.String, java.lang.Object[]> entry : concurrentHashMap.entrySet()) {
            java.lang.String key = entry.getKey();
            if (key.equalsIgnoreCase(strTrim) || normPeerUid(key).equals(strNormPeerUid)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private static java.lang.String normPeerUid(java.lang.String str) {
        return str == null ? "" : str.replace("_", "").toLowerCase(java.util.Locale.ROOT);
    }

    public static long tempChatUinOf(java.lang.String str) {
        java.lang.Object[] objArrTempChatKnownEntry = tempChatKnownEntry(str);
        if (objArrTempChatKnownEntry == null) {
            return 0L;
        }
        return longOf(objArrTempChatKnownEntry[0]);
    }

    /* ===== 临时会话卡片：独立长按菜单（可置顶/免打扰/删除，互不影响其它会话） ===== */
    private static final java.util.Map<android.view.View, java.lang.String> sTempChatViewUid =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<android.view.View, java.lang.String>());

    /** 给临时会话卡片的 View 挂上独立长按（只对该卡片生效） */
    public static void attachTempChatLongPress(android.view.View view, final java.lang.String peerUid) {
        if (view == null || peerUid == null || peerUid.isEmpty()) {
            return;
        }
        String norm = strictKey(peerUid);
        String prev = sTempChatViewUid.get(view);
        if (norm.equals(prev)) {
            return; // 已挂且归属一致，避免重复设置
        }
        sTempChatViewUid.put(view, norm);
        view.setOnLongClickListener(new android.view.View.OnLongClickListener() {
            @Override
            public boolean onLongClick(android.view.View v) {
                try {
                    showTempChatMenu(v.getContext(), peerUid);
                    return true;
                } catch (java.lang.Throwable th) {
                    com.tencent.qqlitepro.util.Log.w("临时会话: 长按菜单异常 " + chain(th));
                    return false;
                }
            }
        });
    }

    /** 临时会话专属菜单 */
    /**
     * 临时会话长按菜单：与宿主会话卡片菜单保持一致（不自建）。
     * 直接复用 ChatCardInjector.showNativeMailMenu 的宿主 SelectDialogFragment 路径，
     * 菜单项（删除/置顶/免打扰/清空消息）全部是宿主原生长按菜单项，
     * 点击行为由 ensureNativeMenuHooks 注册的宿主逻辑处理。
     */
    public static void showTempChatMenu(final android.content.Context context, final java.lang.String peerUid) {
        if (context == null || peerUid == null || peerUid.isEmpty()) {
            return;
        }
        try {
            /* 登记目标 uid（长按菜单仍可识别）
             * 注：卡片渲染已移除，这里不再弹宿主自定义菜单，
             *     仅保留登记，供插件通过 API 读取长按目标。 */
            sMenuTargetUid = normPeerUid(peerUid);
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 登记菜单目标失败 " + chain(th));
        }
    }

    /** 当前长按菜单对应的目标会话（宿主菜单 hook 回调时读取） */
    private static volatile java.lang.String sMenuTargetUid;

    /** 菜单打开时登记目标（供所有菜单 hook 取） */
    public static void registerMenuTarget(java.lang.String uid, java.lang.String nick, int chatType, long uin) {
        sMenuTargetUid = normPeerUid(uid);
        setMenuTargetName(nick);
        sMenuTargetUinLong = uin;
        sMenuTargetChatType = chatType;
    }

    private static volatile int sMenuTargetChatType;
    public static int menuTargetChatType() {
        return sMenuTargetChatType;
    }

    /** 菜单关闭时清空登记目标（防止下一个菜单沿用旧 uid） */
    public static void clearMenuTarget() {
        sMenuTargetUid = null;
        sMenuTargetName = null;
        sMenuTargetUinLong = 0L;
    }

    /** 供宿主菜单 hook（删除/置顶/免打扰）取目标 peerUid */
    public static java.lang.String menuTargetUid() {
        return sMenuTargetUid;
    }

    /** 当前长按菜单目标的展示名 */
    private static volatile java.lang.String sMenuTargetName;

    public static void setMenuTargetName(java.lang.String n) {
        sMenuTargetName = n;
    }

    public static java.lang.String menuTargetName() {
        return sMenuTargetName;
    }

    /** 群聊消息统计入口：登记目标 uin/名称后打开（由群聊菜单调用） */
    public static void noteMenuTarget(long uin, java.lang.String name) {
        sMenuTargetUinLong = uin;
        sMenuTargetName = name;
    }

    private static volatile long sMenuTargetUinLong;

    public static long menuTargetUinLong() {
        return sMenuTargetUinLong;
    }


    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$11, reason: invalid class name */
    static class AnonymousClass11 extends de.robv.android.xposed.XC_MethodHook {
        final /* synthetic */ java.lang.String val$name;

        AnonymousClass11(java.lang.String str) {
            this.val$name = str;
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                com.tencent.qqlitepro.http.QqKernel.patchTempChatRenderArgs(this.val$name, methodHookParam);
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 渲染关口转换失败 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow6));
            }
        }
    }


    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$12, reason: invalid class name */
    static class AnonymousClass12 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass12() {
        }

        protected void beforeHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                com.tencent.qqlitepro.http.QqKernel.dedupTempChatRenderArgs(methodHookParam);
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 列表去重失败 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow6));
            }
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                com.tencent.qqlitepro.http.QqKernel.dedupTempChatRenderMap(methodHookParam.thisObject);
                com.tencent.qqlitepro.http.QqKernel.recordTempChatOrder(methodHookParam.thisObject);
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 列表去重(兜底)失败 " + com.tencent.qqlitepro.http.QqKernel.chain(thRethrow6));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void dedupTempChatRenderArgs(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        java.lang.Object obj = methodHookParam.args[0];
        if (obj instanceof java.util.List) {
            java.util.List list = (java.util.List) obj;
            if (list.size() < 2) {
                return;
            }
            java.util.HashMap map = new java.util.HashMap();
            java.util.HashMap map2 = new java.util.HashMap();
            if (methodHookParam.args[1] instanceof java.util.List) {
                for (java.lang.Object obj2 : (java.util.List) methodHookParam.args[1]) {
                    java.lang.Object objFieldValue = fieldValue(obj2, "a");
                    if (isRecentContactInfo(objFieldValue)) {
                        putTempChatKey(map, map2, obj2, longOf(fieldValue(objFieldValue, "contactId")));
                    }
                }
            }
            java.lang.Object objFieldValue2 = fieldValue(methodHookParam.thisObject, "f");
            if (objFieldValue2 instanceof java.util.Map) {
                for (java.util.Map.Entry<?, ?> entry : ((java.util.Map<?, ?>) objFieldValue2).entrySet()) {
                    putTempChatKey(map, map2, entry.getValue(), longOf(entry.getKey()));
                }
            }
            if (map.isEmpty()) {
                return;
            }
            java.util.HashMap map3 = new java.util.HashMap();
            java.util.HashMap map4 = new java.util.HashMap();
            java.util.Iterator it = list.iterator();
            while (it.hasNext()) {
                long jLongOf = longOf(it.next());
                java.lang.String str = (java.lang.String) map.get(java.lang.Long.valueOf(jLongOf));
                if (str != null) {
                    long jLongValue = map2.containsKey(java.lang.Long.valueOf(jLongOf)) ? ((java.lang.Long) map2.get(java.lang.Long.valueOf(jLongOf))).longValue() : 0L;
                    java.lang.Long l = (java.lang.Long) map4.get(str);
                    if (l == null || jLongValue > l.longValue()) {
                        map4.put(str, java.lang.Long.valueOf(jLongValue));
                        map3.put(str, java.lang.Long.valueOf(jLongOf));
                    }
                }
            }
            java.util.ArrayList arrayList = new java.util.ArrayList(list.size());
            java.util.HashSet hashSet = new java.util.HashSet();
            boolean z = false;
            for (java.lang.Object obj3 : list) {
                long jLongOf2 = longOf(obj3);
                java.lang.String str2 = (java.lang.String) map.get(java.lang.Long.valueOf(jLongOf2));
                if (str2 != null) {
                    if (hashSet.contains(str2) || !java.lang.Long.valueOf(jLongOf2).equals(map3.get(str2))) {
                        z = true;
                    } else {
                        hashSet.add(str2);
                    }
                }
                arrayList.add(obj3);
            }
            if (z) {
                methodHookParam.args[0] = arrayList;
                com.tencent.qqlitepro.util.Log.i("临时会话: 列表去重 id数 " + list.size() + "->" + arrayList.size());
            }
        }
    }

    private static void putTempChatKey(java.util.HashMap<java.lang.Long, java.lang.String> map, java.util.HashMap<java.lang.Long, java.lang.Long> map2, java.lang.Object obj, long j) {
        java.lang.String strTempChatRenderKey;
        if (j == 0 || obj == null || (strTempChatRenderKey = tempChatRenderKey(obj, java.lang.Long.valueOf(j))) == null) {
            return;
        }
        map.put(java.lang.Long.valueOf(j), strTempChatRenderKey);
        map2.put(java.lang.Long.valueOf(j), java.lang.Long.valueOf(tempChatRenderMsgTime(obj)));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void recordTempChatOrder(java.lang.Object obj) {
        if (sTempChatKnown.isEmpty()) {
            return;
        }
        java.lang.Object objFieldValue = fieldValue(obj, "f");
        if (objFieldValue instanceof java.util.Map) {
            int i = 0;
            for (java.util.Map.Entry<?, ?> entry : ((java.util.Map<?, ?>) objFieldValue).entrySet()) {
                java.lang.String strRawTempChatUidOfItem = rawTempChatUidOfItem(entry.getValue(), longOf(entry.getKey()));
                if (strRawTempChatUidOfItem != null) {
                    rememberTempChatOrder(strRawTempChatUidOfItem, i);
                }
                i++;
            }
        }
    }

    /**
     * 从会话列表条目里解析出"临时会话"的 peerUid；不是临时会话则返回 null。
     * 供长按菜单挂载使用，确保只有临时会话卡片被接管。
     */
    public static java.lang.String tempChatPeerUidOfItem(java.lang.Object item) {
        if (item == null) {
            return null;
        }
        try {
            java.lang.Object info = fieldValue(item, "a");
            if (info == null) {
                info = item;
            }
            java.lang.String peerUid = strOf(fieldValue(info, "peerUid"));
            if (peerUid.isEmpty()) {
                peerUid = strOf(fieldValue(item, "peerUid"));
            }
            if (peerUid.isEmpty()) {
                return null;
            }
            // 必须是已登记的临时会话，避免误伤好友/群聊
            return isKnownTempChatPeer(peerUid) ? normPeerUid(peerUid) : null;
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static java.lang.String rawTempChatUidOfItem(java.lang.Object obj, long j) {
        java.lang.String strTempChatRenderKey = tempChatRenderKey(obj, java.lang.Long.valueOf(j));
        if (strTempChatRenderKey == null) {
            return null;
        }
        for (java.lang.String str : sTempChatKnown.keySet()) {
            if (normPeerUid(str).equals(strTempChatRenderKey)) {
                return str;
            }
        }
        return null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /** value 是否为临时会话条目（用于去重前的安全判定） */
    private static boolean isTempChatRenderEntry(java.lang.Object value) {
        try {
            java.lang.Object info = fieldValue(value, "a");
            if (info == null) {
                return false;
            }
            if (!isRecentContactInfo(info)) {
                return false;
            }
            java.lang.String peerUid = strOf(fieldValue(info, "peerUid"));
            if (peerUid.isEmpty()) {
                return false;
            }
            return isKnownTempChatPeer(peerUid);
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    public static void dedupTempChatRenderMap(java.lang.Object obj) {
        java.lang.Object objFieldValue = fieldValue(obj, "f");
        if (objFieldValue instanceof java.util.Map) {
            java.util.Map map = (java.util.Map) objFieldValue;
            if (map.size() < 2) {
                return;
            }
            java.util.HashMap map2 = new java.util.HashMap();
            java.util.ArrayList arrayList = new java.util.ArrayList();
            for (java.util.Map.Entry<?, ?> entry : ((java.util.Map<?, ?>) map).entrySet()) {
                java.lang.Object key = entry.getKey();
                java.lang.Object value = entry.getValue();
                /*
                 * 安全护栏：只对"确实是临时会话"的条目做去重。
                 * 否则一旦 key 计算退化，会把好友/群聊会话也一起删掉，
                 * 表现为"会话列表少了会话 / 卡片顺序错乱"。
                 */
                if (!isTempChatRenderEntry(value)) {
                    continue;
                }
                java.lang.String strTempChatRenderKey = tempChatRenderKey(value, key);
                if (strTempChatRenderKey != null) {
                    java.lang.Object obj2 = map2.get(strTempChatRenderKey);
                    if (obj2 == null) {
                        map2.put(strTempChatRenderKey, key);
                    } else if (tempChatRenderMsgTime(value) > tempChatRenderMsgTime(map.get(obj2))) {
                        arrayList.add(obj2);
                        map2.put(strTempChatRenderKey, key);
                    } else {
                        arrayList.add(key);
                    }
                }
            }
            if (arrayList.isEmpty()) {
                return;
            }
            java.util.Iterator it = arrayList.iterator();
            while (it.hasNext()) {
                map.remove(it.next());
            }
            com.tencent.qqlitepro.util.Log.i("临时会话: 列表去重 移除=" + arrayList.size() + " 剩余=" + map.size());
        }
    }

    private static java.lang.String tempChatRenderKey(java.lang.Object obj, java.lang.Object obj2) {
        /*
         * 修复"多个临时会话卡片被合并 / 顺序连在一起"：
         * 旧逻辑最后无条件 return tempChatKeyByUin(longOf(obj2))，
         * 而 obj2（会话 key）在很多情况下是 0 或相同的占位值，
         * 于是多个不同会话拿到同一个 key 被去重逻辑合并成一张。
         *
         * 新逻辑严格分级：
         *   1) 有 peerUid 且已登记 -> 用 peerUid（最可靠，唯一）
         *   2) 有 peerUid 未登记 -> 仍用 peerUid（不同会话 peerUid 必然不同，不会误合并）
         *   3) 只能靠 uin 反查 -> 仅唯一命中才用
         *   4) 全都不可判定 -> 返回 null，表示"不参与去重"（宁可不合并，也不能错合并）
         */
        java.lang.Object info = fieldValue(obj, "a");
        if (isRecentContactInfo(info)) {
            java.lang.String peerUid = strOf(fieldValue(info, "peerUid"));
            if (!peerUid.isEmpty()) {
                // peerUid 是会话的唯一标识，直接用它，不要求已登记
                return normPeerUid(peerUid);
            }
            long uin = longOf(fieldValue(info, "peerUin"));
            if (uin == 0) {
                uin = longOf(fieldValue(info, "contactId"));
            }
            java.lang.String byUin = tempChatKeyByUin(uin);
            if (byUin != null) {
                return byUin;
            }
        }
        long keyUin = longOf(obj2);
        if (keyUin != 0) {
            return tempChatKeyByUin(keyUin);
        }
        // 无法唯一确定会话身份：不参与去重，避免把不同会话合并
        return null;
    }

    private static java.lang.String tempChatKeyByUin(long j) {
        if (j == 0) {
            return null;
        }
        /*
         * 修复"昵称错乱 / 多个临时会话被并成一个"：
         * 旧实现按 uin 线性遍历，命中第一个就返回。
         * 但多个临时会话可能共享同一个 uin（宿主对未加载资料的会话会给 0 或复用占位值），
         * 于是所有这类会话都被映射到同一个 peerUid，导致：
         *   - 卡片昵称被统一成某一个好友的名字
         *   - 去重逻辑把它们合并成一张卡片
         * 这里改为：只有"唯一命中"时才认这个 uin；命中多个则视为不可判定，返回 null，
         * 由调用方改用 peerUid 作为主键。
         */
        java.lang.String hit = null;
        int count = 0;
        for (java.util.Map.Entry<java.lang.String, java.lang.Object[]> entry : sTempChatKnown.entrySet()) {
            java.lang.Object[] value = entry.getValue();
            if (value != null && longOf(value[0]) == j) {
                count++;
                if (count > 1) {
                    // 存在歧义，宁可不用也不能错配
                    return null;
                }
                hit = normPeerUid(entry.getKey());
            }
        }
        return hit;
    }

    private static long tempChatRenderMsgTime(java.lang.Object obj) {
        java.lang.Object objFieldValue = fieldValue(obj, "a");
        if (isRecentContactInfo(objFieldValue)) {
            obj = objFieldValue;
        }
        return longOf(fieldValue(obj, "msgTime"));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void patchTempChatRenderArgs(java.lang.String str, de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
        java.util.List list;
        java.util.List list2;
        java.lang.Boolean boolIsTempChatTypeCached;
        if ("a".equals(str)) {
            java.lang.Object obj = methodHookParam.args[2];
            /*
             * ===== 在这里捕获会话模板 =====
             *
             * 背景：邮箱卡片 / 临时会话卡片都需要一个 RecentContactInfo 作为
             * 「字段模板」，用来克隆出字段完整的 ChatItem。
             *
             * 原先只有 rememberTempChatTemplate(list) 一条捕获路径，
             * 它要求 list 元素是 RecentContactInfo，但实测该路径从未命中
             * （日志里始终是「会话模板尚未捕获」），导致卡片永远构造失败。
             *
             * 而本分支 args[2] 已经确认是 RecentContactInfo（宿主渲染单条会话时传入），
             * 是更可靠的捕获点，因此在这里顺手记一份。
             */
            if (sTempChatTemplate == null && isRecentContactInfo(obj)) {
                sTempChatTemplate = obj;
                com.tencent.qqlitepro.util.Log.i(
                        "临时会话: 从渲染参数捕获到会话模板（chatType="
                                + intOf(fieldValue(obj, "chatType")) + "）");
            }
            if (isRecentContactInfo(obj) && (boolIsTempChatTypeCached = isTempChatTypeCached(intOf(fieldValue(obj, "chatType")))) != null && boolIsTempChatTypeCached.booleanValue()) {
                String tcUid = strOf(fieldValue(obj, "peerUid"));
                String tcNick = strOf(fieldValue(obj, "peerName"));
                long tcTime = secondsToMs(longOf(fieldValue(obj, "msgTime")));
                /*
                 * ===== 必须在 rememberTempChat 之前读旧时间 =====
                 *
                 * 旧实现是：
                 *     rememberTempChat(...);                       // 这里把 known[2] 更新成 tcTime
                 *     long oldTime = known[2];                     // 读到的已经是新时间
                 *     if (tcTime > oldTime && oldTime > 0) ...     // tcTime > tcTime → 恒 false
                 *
                 * 结果「新消息 Toast」永远不会弹（用户反馈的问题）。
                 * 现在先把旧值和旧预览取出来，再登记。
                 */
                java.lang.Object[] knownBefore = sTempChatKnown.get(tcUid);
                long oldTime = knownBefore != null ? longOf(knownBefore[2]) : 0L;
                String oldPrev = knownBefore != null ? previewOf(knownBefore) : "";
                rememberTempChat(tcUid, longOf(fieldValue(obj, "peerUin")), tcNick, tcTime, 1);
                /*
                 * 只在「这条消息的时间比该会话已记录的时间更新」时弹，
                 * 避免每次渲染/bind 都重复提示同一条消息。
                 */
                try {
                    if (tcTime > oldTime && oldTime > 0) {
                        com.tencent.qqlitepro.util.EventToast.tempChat(
                                tcNick.replace(TEMP_CHAT_TAG, "").trim(), oldPrev);
                    }
                } catch (Throwable ignored) {
                }
                java.lang.Object objBuildTempChatRenderCopy = buildTempChatRenderCopy(obj);
                if (objBuildTempChatRenderCopy != null) {
                    methodHookParam.args[2] = objBuildTempChatRenderCopy;
                    return;
                }
                return;
            }
            return;
        }
        java.lang.Object obj2 = "e".equals(str) ? methodHookParam.args[0] : null;
        if (obj2 != null) {
            java.lang.Object objFieldValue = fieldValue(obj2, "changedList");
            list2 = objFieldValue instanceof java.util.List ? (java.util.List) objFieldValue : null;
            java.lang.Object objFieldValue2 = fieldValue(obj2, "sortedContactList");
            list = objFieldValue2 instanceof java.util.List ? (java.util.List) objFieldValue2 : null;
        } else {
            list = methodHookParam.args[0] instanceof java.util.List ? (java.util.List) methodHookParam.args[0] : null;
            list2 = methodHookParam.args[1] instanceof java.util.List ? (java.util.List) methodHookParam.args[1] : null;
        }
        if (list2 == null) {
            return;
        }
        if (list2.isEmpty() && (list == null || list.isEmpty())) {
            return;
        }
        java.util.ArrayList arrayList = new java.util.ArrayList(list2);
        java.util.ArrayList arrayList2 = list != null ? new java.util.ArrayList(list) : null;
        rememberTempChatTemplate(arrayList);
        int iPatchTempChatEntriesInPlace = patchTempChatEntriesInPlace(arrayList);
        /*
         * 临时会话直接作为普通会话条目插入主会话列表（按最后消息时间排序），
         * 与宿主真实会话一致（昵称/头像/未读/时间/预览 + 原生长按菜单）。
         */
        int iEnsureTempChatsFromKnown = ensureTempChatsFromKnown(arrayList, list, null);
        if (iPatchTempChatEntriesInPlace == 0 && iEnsureTempChatsFromKnown == 0) {
            return;
        }
        if (obj2 != null) {
            de.robv.android.xposed.XposedHelpers.setObjectField(obj2, "changedList", arrayList);
            if (arrayList2 != null) {
                de.robv.android.xposed.XposedHelpers.setObjectField(obj2, "sortedContactList", arrayList2);
            }
        } else {
            methodHookParam.args[1] = arrayList;
            if (arrayList2 != null) {
                methodHookParam.args[0] = arrayList2;
            }
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 渲染关口 " + str + "() 转换=" + iPatchTempChatEntriesInPlace + " 补登记=" + iEnsureTempChatsFromKnown + " size=" + arrayList.size());
    }

    private static int patchTempChatEntriesInPlace(java.util.List<?> list) {
        if (list == null || list.isEmpty()) {
            return 0;
        }
        int i = 0;
        for (int i2 = 0; i2 < list.size(); i2++) {
            try {
                java.lang.Object obj = list.get(i2);
                if (isRecentContactInfo(obj)) {
                    int iIntOf = intOf(fieldValue(obj, "chatType"));
                    if (java.lang.Boolean.TRUE.equals(isTempChatTypeCached(iIntOf))) {
                        rememberTempChat(strOf(fieldValue(obj, "peerUid")), longOf(fieldValue(obj, "peerUin")), strOf(fieldValue(obj, "peerName")), secondsToMs(longOf(fieldValue(obj, "msgTime"))), iIntOf);
                        setTempChatPreview(strOf(fieldValue(obj, "peerUid")), previewTextOfAbstract(fieldValue(obj, "abstractContent")));
                        java.lang.Object objBuildTempChatRenderCopy = buildTempChatRenderCopy(obj);
                        if (objBuildTempChatRenderCopy != null && replaceAt(list, i2, objBuildTempChatRenderCopy)) {
                            i++;
                        }
                    }
                }
            } catch (java.lang.Throwable unused) {
            }
        }
        return i;
    }

    private static java.lang.Object buildTempChatRenderCopy(java.lang.Object obj) {
        try {
            java.lang.Object objNewInstance = cls("com.tencent.qqnt.kernel.nativeinterface.RecentContactInfo").newInstance();
            copyFields(obj, objNewInstance);
            de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "peerName", tempChatDisplayName(strOf(fieldValue(obj, "peerUid")), strOf(fieldValue(obj, "peerName"))));
            /*
             * 修复"临时会话卡片位置错乱、顺序连在一起"：
             * 旧实现无条件把 chatType/sessionType 改成 1。
             * 但不同临时会话可能来自不同会话类型，强行统一会让宿主把它们
             * 归到同一分组并紧邻排列（表现为多个卡片挤在一起）。
             * 这里只补齐非法值，不覆盖宿主原本给出的类型。
             */
            int origChatType = intOf(fieldValue(obj, "chatType"));
            if (origChatType <= 0) {
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "chatType", 1);
            }
            int origSessionType = intOf(fieldValue(obj, "sessionType"));
            if (origSessionType <= 0) {
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "sessionType", 1);
            }
            java.lang.Object objFieldValue = fieldValue(objNewInstance, "abstractContent");
            if (!(objFieldValue instanceof java.util.List) || ((java.util.List) objFieldValue).isEmpty()) {
                java.lang.String strPreviewOf = previewOf(sTempChatKnown.get(strOf(fieldValue(obj, "peerUid"))));
                if (!strPreviewOf.isEmpty()) {
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "abstractContent", buildAbstractContent(strPreviewOf));
                }
            }
            return objNewInstance;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 复制渲染条目失败 " + chain(thRethrow6));
            return null;
        }
    }

    private static java.util.ArrayList buildAbstractContent(java.lang.String str) {
        java.util.ArrayList arrayList = new java.util.ArrayList();
        if (str != null && !str.isEmpty()) {
            try {
                java.lang.Object objNewInstance = cls("com.tencent.qqnt.kernel.nativeinterface.MsgAbstractElement").newInstance();
                de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "elementType", 1);
                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "content", str);
                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "elementSubType", 0);
                de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "index", 0);
                arrayList.add(objNewInstance);
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("临时会话: 构造消息预览失败 " + chain(thRethrow6));
            }
        }
        return arrayList;
    }

    private static java.lang.String tempChatDisplayName(java.lang.String str, java.lang.String str2) {
        java.lang.String strTrim = str2 == null ? "" : str2.trim();
        if (strTrim.isEmpty() || strTrim.equals(str) || strTrim.startsWith("u_") || strTrim.length() > 40) {
            /*
             * 修复"多个临时会话昵称被统一成同一个好友名"：
             * 旧实现直接 sTempChatKnown.get(str)，要求 key 与原始 peerUid 完全一致；
             * 而登记表可能存的是不同大小写/下划线形式，查不到就回退成空，
             * 之后再由上层拿到错误名字。
             * 改用 tempChatKnownEntry（内部做归一化 + 忽略大小写匹配），
             * 并且只有确实命中本会话时才采用该名字。
             */
            java.lang.Object[] objArr = tempChatKnownEntry(str);
            strTrim = objArr != null ? strOf(objArr[1]) : "";
            if (strTrim.isEmpty()) {
                java.lang.Object[] objArr2 = sTempChatPending.get(str);
                strTrim = objArr2 != null ? strOf(objArr2[2]) : "";
            }
        }
        if (!strTrim.isEmpty() && !strTrim.equals(str)) {
            str = strTrim;
        }
        if (str.contains(TEMP_CHAT_TAG)) {
            return str;
        }
        return str + TEMP_CHAT_TAG;
    }

    private static void rememberTempChatTemplate(java.util.List<?> list) {
        java.lang.Object obj = null;
        for (java.lang.Object obj2 : list) {
            if (isRecentContactInfo(obj2)) {
                int iIntOf = intOf(fieldValue(obj2, "chatType"));
                if (java.lang.Boolean.TRUE.equals(isTempChatTypeCached(iIntOf))) {
                    continue;
                } else if (iIntOf == 1) {
                    sTempChatTemplate = obj2;
                    return;
                } else if (obj == null) {
                    obj = obj2;
                }
            }
        }
        if (obj != null) {
            sTempChatTemplate = obj;
        }
    }

    private static int ensureTempChatsFromKnown(java.util.List<?> list, java.lang.Object obj, java.lang.Object obj2) {
        if (sTempChatKnown.isEmpty()) {
            return 0;
        }
        java.util.HashSet<Long> usedContactIds = new java.util.HashSet<>();
        java.util.HashSet<String> presentUids = new java.util.HashSet<>();
        boolean hasIdList = obj instanceof java.util.List;
        if (hasIdList) {
            for (java.lang.Object one : (java.util.List) obj) {
                long id = longOf(one);
                if (id != 0) {
                    usedContactIds.add(java.lang.Long.valueOf(id));
                }
            }
        }
        // 模板条目 & 已存在的会话
        java.lang.Object template = null;
        for (java.lang.Object it : list) {
            if (isRecentContactInfo(it)) {
                if (template == null) {
                    template = it;
                }
                java.lang.String uid = strOf(fieldValue(it, "peerUid"));
                if (!uid.isEmpty()) {
                    presentUids.add(normPeerUid(uid));
                }
            }
        }
        if (template == null) {
            template = sTempChatTemplate;
        }
        if (template == null) {
            return 0;
        }

        /*
         * 关键修复："多个临时会话卡片连在一起 / 位置集中"。
         *
         * 旧实现边遍历边 insertAt：每次插入都会改变 list 索引，
         * 后续会话计算出的插入点被前面的插入推挤，最终全部堆在相邻位置。
         *
         * 新实现：
         *   1) 先把所有"缺失的"临时会话收集起来（含各自的 msgTime）
         *   2) 按 msgTime 从新到旧排序
         *   3) 逐个插入 —— 因为始终是从新到旧插入，后插入的一定落在更靠后的位置，
         *      已排好的顺序不会被破坏，每个会话都停在正确的时间位。
         */
        java.util.ArrayList<java.lang.Object> planned = new java.util.ArrayList<>();
        java.util.ArrayList<Long> plannedTimes = new java.util.ArrayList<>();
        java.util.ArrayList<Long> plannedContactIds = new java.util.ArrayList<>();

        java.util.ArrayList<java.util.Map.Entry> sorted = new java.util.ArrayList<>(sTempChatKnown.entrySet());
        sorted.sort(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda18());

        for (java.util.Map.Entry entry : sorted) {
            java.lang.String uid = (java.lang.String) entry.getKey();
            if (presentUids.contains(normPeerUid(uid))) {
                continue;
            }
            java.lang.Object[] value = (java.lang.Object[]) entry.getValue();
            long uin = value != null ? longOf(value[0]) : 0L;
            if (uin != 0 && usedContactIds.contains(java.lang.Long.valueOf(uin))) {
                continue;
            }
            /* 这里只合成 RecentContactInfo（数据源层要求），不能塞 ChatItem */
            java.lang.Object info = buildTempChatInfoRecentInfoOnly(template, uid, uin, 1,
                    value != null ? strOf(value[1]) : "",
                    value != null ? longOf(value[2]) : 0L);
            if (info == null) {
                continue;
            }
            presentUids.add(normPeerUid(uid));
            planned.add(info);
            plannedTimes.add(java.lang.Long.valueOf(longOf(fieldValue(info, "msgTime"))));
            long cid = longOf(fieldValue(info, "contactId"));
            plannedContactIds.add(java.lang.Long.valueOf(cid));
            if (cid != 0) {
                usedContactIds.add(java.lang.Long.valueOf(cid));
            }
        }

        if (planned.isEmpty()) {
            return 0;
        }

        // 按 msgTime 从新到旧（稳定），保证多次插入不乱序
        java.util.ArrayList<Integer> order = new java.util.ArrayList<>();
        for (int k = 0; k < planned.size(); k++) {
            order.add(java.lang.Integer.valueOf(k));
        }
        final java.util.ArrayList<Long> times = plannedTimes;
        order.sort(new java.util.Comparator<java.lang.Integer>() {
            @Override
            public int compare(java.lang.Integer a, java.lang.Integer b) {
                return java.lang.Long.compare(times.get(b).longValue(), times.get(a).longValue());
            }
        });

        int inserted = 0;
        java.util.List idList = hasIdList ? (java.util.List) obj : null;
        for (int k = 0; k < order.size(); k++) {
            int idx = order.get(k).intValue();
            long t = plannedTimes.get(idx).longValue();
            if (insertAt(list, tempChatInsertIndex(list, t), planned.get(idx))) {
                inserted++;
                long cid = plannedContactIds.get(idx).longValue();
                if (idList != null && cid != 0) {
                    int pos = tempChatIdInsertIndex(obj2, idList, list, t, cid);
                    insertAt(idList, pos, java.lang.Long.valueOf(cid));
                }
            }
        }
        return inserted;
    }

    static /* synthetic */ int lambda$ensureTempChatsFromKnown$19(java.util.Map.Entry entry, java.util.Map.Entry entry2) {
        /*
         * 修复"临时会话卡片顺序错乱 / 每次刷新顺序都在变"：
         * 旧比较器在 order 相同时返回 0，排序不稳定（TimSort 对相等元素不保序，
         * 且 Map 遍历顺序本身不固定），表现为卡片顺序来回跳。
         * 现在：
         *   1) 置顶的排前面
         *   2) 再按 order（越新越靠前）
         *   3) order 相同则按 peerUid 字典序，保证确定性
         */
        // 置顶表用严格键保存，这里也必须用原样键查询
        java.lang.String uidA = strictKey(strOf(entry.getKey()));
        java.lang.String uidB = strictKey(strOf(entry2.getKey()));
        boolean topA = isTempChatTop(uidA);
        boolean topB = isTempChatTop(uidB);
        if (topA != topB) {
            return topA ? -1 : 1;
        }
        int oA = orderOf((java.lang.Object[]) entry.getValue());
        int oB = orderOf((java.lang.Object[]) entry2.getValue());
        if (oA < 0) {
            oA = Integer.MAX_VALUE;
        }
        if (oB < 0) {
            oB = Integer.MAX_VALUE;
        }
        if (oA != oB) {
            return java.lang.Integer.compare(oA, oB);
        }
        return uidA.compareTo(uidB);
    }

    private static int tempChatIdInsertIndex(java.lang.Object obj, java.util.List<?> list, java.util.List<?> list2, long j, long j2) {
        java.lang.Long l;
        java.util.HashMap map = new java.util.HashMap();
        for (java.lang.Object obj2 : list2) {
            if (isRecentContactInfo(obj2)) {
                map.put(java.lang.Long.valueOf(longOf(fieldValue(obj2, "contactId"))), java.lang.Long.valueOf(longOf(fieldValue(obj2, "msgTime"))));
            }
        }
        java.lang.Object objFieldValue = fieldValue(obj, "f");
        if (objFieldValue instanceof java.util.Map) {
            java.util.Iterator it = ((java.util.Map) objFieldValue).values().iterator();
            while (it.hasNext()) {
                java.lang.Object objFieldValue2 = fieldValue(it.next(), "a");
                if (isRecentContactInfo(objFieldValue2)) {
                    long jLongOf = longOf(fieldValue(objFieldValue2, "contactId"));
                    if (!map.containsKey(java.lang.Long.valueOf(jLongOf))) {
                        map.put(java.lang.Long.valueOf(jLongOf), java.lang.Long.valueOf(longOf(fieldValue(objFieldValue2, "msgTime"))));
                    }
                }
            }
        }
        for (int i = 0; i < list.size(); i++) {
            long jLongOf2 = longOf(list.get(i));
            if (jLongOf2 != j2 && (l = (java.lang.Long) map.get(java.lang.Long.valueOf(jLongOf2))) != null && l.longValue() < j) {
                return i;
            }
        }
        return list.size();
    }

    private static int tempChatInsertIndex(java.util.List<?> list, long j) {
        for (int i = 0; i < list.size(); i++) {
            java.lang.Object obj = list.get(i);
            if (isRecentContactInfo(obj) && longOf(fieldValue(obj, "msgTime")) < j) {
                return i;
            }
        }
        return list.size();
    }

    private static boolean insertAt(java.util.List list, int i, java.lang.Object obj) {
        try {
            list.add(i, obj);
            return true;
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static boolean replaceAt(java.util.List list, int i, java.lang.Object obj) {
        try {
            list.set(i, obj);
            return true;
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static int hookTempChatRecv(java.lang.String str, java.lang.String str2) {
        try {
            java.lang.Class<?> cls = cls(str);
            if (cls == null) {
                return 0;
            }
            int i = 0;
            for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                if (str2.equals(method.getName())) {
                    java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                    if (parameterTypes.length == 1 && java.util.Collection.class.isAssignableFrom(parameterTypes[0])) {
                        de.robv.android.xposed.XposedBridge.hookMethod(method, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass13());
                        i++;
                    }
                }
            }
            return i;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: hook " + str + "." + str2 + " 失败 " + chain(thRethrow6));
            return 0;
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$13, reason: invalid class name */
    static class AnonymousClass13 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass13() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            java.lang.Object obj = methodHookParam.thisObject;
            if (obj != null && obj.getClass().getName().contains("PlatformRecentContactsDataSource")) {
                com.tencent.qqlitepro.http.QqKernel.noteTempChatDatasource(obj);
            }
            java.lang.Object obj2 = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
            if (obj2 instanceof java.util.Collection) {
                com.tencent.qqlitepro.http.QqKernel.scanTempChatRecords((java.util.Collection) obj2, obj);
            }
        }
    }

    private static int hookTempChatInfo(java.lang.String str) {
        java.lang.reflect.Method methodFindMethod;
        try {
            java.lang.Class<?> cls = cls(str);
            if (cls == null || (methodFindMethod = findMethod(cls, "onTempChatInfoUpdate", cls("com.tencent.qqnt.kernel.nativeinterface.TempChatInfo"))) == null) {
                return 0;
            }
            de.robv.android.xposed.XposedBridge.hookMethod(methodFindMethod, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass14());
            return 1;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: hook " + str + " 失败 " + chain(thRethrow6));
            return 0;
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$14, reason: invalid class name */
    static class AnonymousClass14 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass14() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            java.lang.Object obj = (methodHookParam.args == null || methodHookParam.args.length <= 0) ? null : methodHookParam.args[0];
            if (obj != null) {
                com.tencent.qqlitepro.http.QqKernel.forceShowTempChat(obj);
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void scanTempChatRecords(java.util.Collection<?> collection, java.lang.Object obj) {
        try {
            for (java.lang.Object obj2 : collection) {
                if (obj2 != null) {
                    int iIntOf = intOf(invokeGetterAny(obj2, "getChatType", "chatType"));
                    java.lang.String strStrOf = strOf(invokeGetterAny(obj2, "getPeerUid", "peerUid"));
                    long jLongOf = longOf(invokeGetterAny(obj2, "getMsgId", "msgId"));
                    if (jLongOf != 0) {
                        java.util.Set<java.lang.String> set = sTempChatSeen;
                        if (set.size() > 512) {
                            set.clear();
                        }
                        if (!set.add(iIntOf + "#" + strStrOf + "#" + jLongOf)) {
                        }
                    }
                    java.lang.Boolean boolIsTempChatTypeCached = isTempChatTypeCached(iIntOf);
                    if (boolIsTempChatTypeCached != null && boolIsTempChatTypeCached.booleanValue() && !strStrOf.isEmpty()) {
                        com.tencent.qqlitepro.util.Log.i("临时会话: 命中临时会话 chatType=" + iIntOf + " peerUid=" + strStrOf);
                        registerTempChat(strStrOf, longOf(invokeGetterAny(obj2, "getPeerUin", "peerUin")), iIntOf, strOf(invokeGetterAny(obj2, "getSendMemberName", "getSendNickName", "getPeerName", "sendMemberName", "sendNickName", "peerName")), longOf(invokeGetterAny(obj2, "getMsgTime", "msgTime")), obj);
                        setTempChatPreview(strStrOf, previewTextOfMessage(obj2));
                    }
                }
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 扫描消息失败 " + chain(thRethrow6));
        }
    }

    /**
     * 【诊断】打印第一条公告正文的原始字符，用于定位「每行开头多出一个 &」的问题。
     *
     * 输出转义形式（换行/回车/制表等都显式写出），
     * 这样能一眼看出换行到底是 LF 还是 CR 还是被替换成了 '&'。
     */
    static void dumpFirstBulletinRaw(java.lang.Object bulletinObj) {
        try {
            Object feeds = fieldValue(bulletinObj, "feedsRecords");
            if (!(feeds instanceof java.util.List) || ((java.util.List) feeds).isEmpty()) {
                return;
            }
            Object first = ((java.util.List) feeds).get(0);
            /* 公告正文可能在 first.content 或 first 的某个字段里 */
            String content = null;
            for (String f : new String[]{"content", "text", "msg", "summary", "title"}) {
                Object v = fieldValue(first, f);
                if (v instanceof String && !((String) v).isEmpty()) {
                    if ("content".equals(f)) {
                        content = (String) v;
                        break;
                    }
                    if (content == null) {
                        content = (String) v;
                    }
                }
            }
            if (content == null) {
                /* 兜底：把 first 的所有 String 字段名+长度打出来，便于找对字段 */
                StringBuilder sb = new StringBuilder("群公告: 字段探测 ");
                try {
                    for (java.lang.reflect.Field f : first.getClass().getDeclaredFields()) {
                        if (f.getType() != String.class) {
                            continue;
                        }
                        f.setAccessible(true);
                        Object v = f.get(first);
                        if (v instanceof String) {
                            int len = ((String) v).length();
                            if (len > 20) {
                                sb.append(f.getName()).append("(").append(len).append(") ");
                            }
                        }
                    }
                } catch (Throwable ignored) {
                }
                com.tencent.qqlitepro.util.Log.i(sb.toString());
                return;
            }
            /* 转义输出，长度截断到 400 字符 */
            String esc = escapeForLog(content);
            if (esc.length() > 400) {
                esc = esc.substring(0, 400) + "…";
            }
            com.tencent.qqlitepro.util.Log.i("群公告原文(转义): " + esc);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("dumpFirstBulletinRaw 失败 " + t);
        }
    }

    /** 对外暴露的转义输出（供其它 hook 打诊断日志） */
    public static String escapeForLogPublic(String s) {
        String e = escapeForLog(s);
        if (e != null && e.length() > 500) {
            e = e.substring(0, 500) + "…";
        }
        return e == null ? "" : e;
    }

    /** 把不可见字符转成可读转义形式 */
    private static String escapeForLog(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(s.length() + 32);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\n') {
                sb.append("\\n");
            } else if (c == '\r') {
                sb.append("\\r");
            } else if (c == '\t') {
                sb.append("\\t");
            } else if (c < 0x20 || c > 0x7E) {
                sb.append(String.format("\\u%04x", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static java.lang.String previewTextOfMessage(java.lang.Object obj) {
        java.lang.Object objFieldValue;
        try {
            java.lang.Object objInvokeGetterAny = invokeGetterAny(obj, "getElements", "elements");
            if (!(objInvokeGetterAny instanceof java.util.List)) {
                return "";
            }
            java.util.List list = (java.util.List) objInvokeGetterAny;
            for (java.lang.Object obj2 : list) {
                if (obj2 != null && (objFieldValue = fieldValue(obj2, "textElement")) != null) {
                    java.lang.String strStrOf = strOf(fieldValue(objFieldValue, "content"));
                    if (!strStrOf.isEmpty()) {
                        return strStrOf;
                    }
                }
            }
            for (java.lang.Object obj3 : list) {
                if (obj3 != null) {
                    if (fieldValue(obj3, "picElement") != null) {
                        return "[图片]";
                    }
                    if (fieldValue(obj3, "pttElement") != null) {
                        return "[语音]";
                    }
                    if (fieldValue(obj3, "videoElement") != null) {
                        return "[视频]";
                    }
                    if (fieldValue(obj3, "fileElement") != null) {
                        return "[文件]";
                    }
                    if (fieldValue(obj3, "faceElement") == null && fieldValue(obj3, "marketFaceElement") == null) {
                        if (fieldValue(obj3, "arkElement") != null || fieldValue(obj3, "structMsgElement") != null) {
                            return "[卡片消息]";
                        }
                    }
                    return "[表情]";
                }
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 解析消息预览失败 " + chain(thRethrow6));
        }
        return "";
    }

    public static java.lang.String previewTextOfAbstract(java.lang.Object obj) {
        if (!(obj instanceof java.util.List)) {
            return "";
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.Object obj2 : (java.util.List) obj) {
            if (obj2 != null) {
                int iIntOf = intOf(fieldValue(obj2, "elementType"));
                java.lang.String strStrOf = strOf(fieldValue(obj2, "content"));
                if (iIntOf != 8) {
                    if (iIntOf == 6) {
                        sb.append("[表情]");
                    } else if (iIntOf == 2) {
                        sb.append("[图片]");
                    } else if (iIntOf == 4 || iIntOf == 21) {
                        sb.append("[语音]");
                    } else if (iIntOf == 5) {
                        sb.append("[视频]");
                    } else if (iIntOf == 3) {
                        sb.append("[文件]");
                    } else if (!strStrOf.isEmpty()) {
                        sb.append(strStrOf);
                    }
                    if (sb.length() > 0) {
                        break;
                    }
                } else {
                    continue;
                }
            }
        }
        java.lang.String strTrim = sb.toString().trim();
        return strTrim.length() > 80 ? strTrim.substring(0, 80) : strTrim;
    }

    private static java.lang.Object invokeGetterAny(java.lang.Object obj, java.lang.String... strArr) {
        if (obj == null) {
            return null;
        }
        for (java.lang.String str : strArr) {
            try {
                java.lang.reflect.Method method = obj.getClass().getMethod(str, new java.lang.Class[0]);
                method.setAccessible(true);
                return method.invoke(obj, new java.lang.Object[0]);
            } catch (java.lang.Throwable unused) {
            }
        }
        for (java.lang.String str2 : strArr) {
            try {
                return de.robv.android.xposed.XposedHelpers.getObjectField(obj, str2);
            } catch (java.lang.Throwable unused2) {
            }
        }
        return null;
    }

    private static java.lang.Boolean isTempChatType(int i) {
        java.lang.Object objTempChatKernelService = tempChatKernelService();
        if (objTempChatKernelService == null) {
            return null;
        }
        try {
            java.lang.reflect.Method method = objTempChatKernelService.getClass().getMethod("IsTempChatType", java.lang.Integer.TYPE);
            method.setAccessible(true);
            java.lang.Object objInvoke = method.invoke(objTempChatKernelService, java.lang.Integer.valueOf(i));
            if (objInvoke instanceof java.lang.Boolean) {
                return (java.lang.Boolean) objInvoke;
            }
            return null;
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    private static java.lang.Boolean isTempChatTypeCached(int i) {
        java.util.concurrent.ConcurrentHashMap<java.lang.Integer, java.lang.Boolean> concurrentHashMap = sTempChatTypeCache;
        java.lang.Boolean bool = concurrentHashMap.get(java.lang.Integer.valueOf(i));
        if (bool != null) {
            return bool;
        }
        if (!isRealTempChatType(i)) {
            java.lang.Boolean bool2 = java.lang.Boolean.FALSE;
            concurrentHashMap.put(java.lang.Integer.valueOf(i), bool2);
            return bool2;
        }
        java.lang.Boolean boolIsTempChatType = isTempChatType(i);
        if (boolIsTempChatType != null) {
            concurrentHashMap.put(java.lang.Integer.valueOf(i), boolIsTempChatType);
        }
        return boolIsTempChatType;
    }

    private static java.lang.Object tempChatKernelService() {
        if (sKernelMsgSvc != null) {
            return sKernelMsgSvc;
        }
        try {
            java.lang.Object objCallStaticNoArg = callStaticNoArg(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g");
            if (objCallStaticNoArg == null) {
                return null;
            }
            for (java.lang.reflect.Method method : objCallStaticNoArg.getClass().getMethods()) {
                if (method.getParameterTypes().length == 0 && method.getReturnType() != java.lang.Void.TYPE) {
                    try {
                        java.lang.Object objInvoke = method.invoke(objCallStaticNoArg, new java.lang.Object[0]);
                        if (objInvoke != null && hasIntMethod(objInvoke.getClass(), "IsTempChatType")) {
                            sKernelMsgSvc = objInvoke;
                            com.tencent.qqlitepro.util.Log.i("临时会话: 内核消息服务=" + objInvoke.getClass().getName() + " via " + method.getName());
                            return objInvoke;
                        }
                    } catch (java.lang.Throwable unused) {
                        continue;
                    }
                }
            }
            return null;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 获取内核消息服务失败 " + chain(thRethrow6));
            return null;
        }
    }

    private static boolean hasIntMethod(java.lang.Class<?> cls, java.lang.String str) {
        try {
            cls.getMethod(str, java.lang.Integer.TYPE);
            return true;
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static java.lang.Object callStaticNoArg(java.lang.Class<?> cls, java.lang.String str) {
        try {
            java.lang.reflect.Method method = cls.getMethod(str, new java.lang.Class[0]);
            method.setAccessible(true);
            return method.invoke(null, new java.lang.Object[0]);
        } catch (java.lang.Throwable unused) {
            return null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void forceShowTempChat(java.lang.Object obj) {
        try {
            java.lang.String strStrOf = strOf(fieldValue(obj, "peerUid"));
            int iIntOf = intOf(fieldValue(obj, "chatType"));
            java.lang.String strStrOf2 = strOf(fieldValue(obj, "fromNick"));
            com.tencent.qqlitepro.util.Log.i("临时会话: 收到临时会话更新 peerUid=" + strStrOf + " chatType=" + iIntOf + " group=" + strOf(fieldValue(obj, "groupCode")) + " nick=" + strStrOf2);
            if (!strStrOf.isEmpty() && isRealTempChatType(iIntOf)) {
                /*
                 * 修复"多个临时会话昵称统一变成同一个名字 / 卡片位置错乱"：
                 * 旧代码这里把 uin 硬编码成 0，导致所有临时会话在登记表里 uin 都是 0。
                 * 而 tempChatKeyByUin(0) 无法区分会话 → 渲染时全部命中同一条记录，
                 * 于是昵称被统一成某一条，卡片也被去重逻辑挤在一起。
                 * 这里尽量从消息对象里取出真实 uin/peerUin/contactId。
                 */
                long uin = longOf(fieldValue(obj, "peerUin"));
                if (uin == 0) {
                    uin = longOf(fieldValue(obj, "contactId"));
                }
                if (uin == 0) {
                    uin = longOf(fieldValue(obj, "senderUin"));
                }
                long msgTime = longOf(fieldValue(obj, "msgTime"));
                registerTempChat(strStrOf, uin, iIntOf, strStrOf2, msgTime, null);
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 处理失败 " + chain(thRethrow6));
        }
    }

    /** 当前临时会话数据所属的账号 uid（切换账号时用于隔离） */
    private static volatile java.lang.String sTempChatOwnerUid = "";

    /** 取当前登录账号 uid（用 selfUid 保证与实际渲染的账号一致） */
    private static java.lang.String currentOwnerUid() {
        try {
            String uid = selfUidPublic();
            if (uid != null && !uid.isEmpty()) {
                return uid;
            }
            String uin = selfUin();
            return uin == null ? "" : uin;
        } catch (Throwable ignored) {
            return "";
        }
    }

    /**
     * 若登录账号已变，清空上一个账号的临时会话数据。
     * 这是"切换账号后仍显示旧账号临时会话卡片"的根因修复点。
     * @return true 表示发生了切换（调用方应触发列表刷新）
     */
    public static boolean ensureTempChatOwner() {
        try {
            String owner = currentOwnerUid();
            if (owner.isEmpty()) {
                return false;
            }
            if (owner.equals(sTempChatOwnerUid)) {
                return false;
            }
            boolean had = !sTempChatKnown.isEmpty();
            sTempChatKnown.clear();
            sDataRev++;
            try {
                sTempChatUnread.clear();
            } catch (Throwable ignored) {
            }
            sTempChatOwnerUid = owner;
            com.tencent.qqlitepro.util.Log.i("临时会话: 账号切换为 " + owner
                    + (had ? "，已清空旧账号的临时会话" : ""));
            /* 立刻载入新账号自己的登记 */
            loadTempChatKnown();
            return had;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void loadTempChatKnown() {
        loadTempChatUnread();
        java.lang.String string;
        try {
            android.content.Context contextAppContext = appContext();
            String owner = currentOwnerUid();
            if (!owner.isEmpty()) {
                sTempChatOwnerUid = owner;
            }
            String prefKey = TEMP_CHAT_PREF_KEY
                    + (sTempChatOwnerUid.isEmpty() ? "" : ("_" + sTempChatOwnerUid));
            if (contextAppContext != null && (string = contextAppContext.getSharedPreferences(TEMP_CHAT_PREF, 0).getString(prefKey, "")) != null && !string.isEmpty()) {
                for (java.lang.String str : string.split("\n")) {
                    java.lang.String[] strArrSplit = str.split("\t", -1);
                    if (strArrSplit.length >= 4 && !strArrSplit[0].isEmpty()) {
                        try {
                            int i = strArrSplit.length > 4 ? java.lang.Integer.parseInt(strArrSplit[4]) : 1;
                            /*
                             * 注意这里是「判断这条记录是不是临时会话」，
                             * 用的是原始存的 chatType（99/100）。
                             *
                             * 不能先归一化再判断 —— 归一成 1 之后
                             * isRealTempChatType 会返回 false，
                             * 整条记录被丢弃，临时会话列表就空了。
                             *
                             * 归一化（<=0 → 1）放到存进 map 的时候做，
                             * 即下面的 building 处。
                             */
                            if (isRealTempChatType(i)) {
                                int storeType = i > 0 ? i : 1;
                                sTempChatKnown.put(strArrSplit[0], new java.lang.Object[]{java.lang.Long.valueOf(java.lang.Long.parseLong(strArrSplit[1])), strArrSplit[2], java.lang.Long.valueOf(java.lang.Long.parseLong(strArrSplit[3])), java.lang.Integer.valueOf(storeType), java.lang.Integer.valueOf(strArrSplit.length > 5 ? java.lang.Integer.parseInt(strArrSplit[5]) : -1), strArrSplit.length > 6 ? strArrSplit[6] : ""});
                            }
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
                sDataRev++;
                com.tencent.qqlitepro.util.Log.i("临时会话: 载入持久登记 " + sTempChatKnown.size() + " 条");
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 载入持久登记失败 " + chain(thRethrow6));
        }
    }

    private static void saveTempChatKnown() {
        try {
            android.content.Context contextAppContext = appContext();
            if (contextAppContext == null) {
                return;
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            for (java.util.Map.Entry<java.lang.String, java.lang.Object[]> entry : sTempChatKnown.entrySet()) {
                java.lang.Object[] value = entry.getValue();
                if (value != null) {
                    sb.append(entry.getKey());
                    sb.append('\t');
                    sb.append(longOf(value[0]));
                    sb.append('\t');
                    sb.append(strOf(value[1]).replace('\t', ' ').replace('\n', ' '));
                    sb.append('\t');
                    sb.append(longOf(value[2]));
                    sb.append('\t');
                    sb.append(intOf(value[3]));
                    sb.append('\t');
                    sb.append(orderOf(value));
                    sb.append('\t');
                    sb.append(previewOf(value).replace('\t', ' ').replace('\n', ' '));
                    sb.append('\n');
                }
            }
            String prefKey = TEMP_CHAT_PREF_KEY
                    + (sTempChatOwnerUid.isEmpty() ? "" : ("_" + sTempChatOwnerUid));
            contextAppContext.getSharedPreferences(TEMP_CHAT_PREF, 0).edit()
                    .putString(prefKey, sb.toString()).apply();
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 保存持久登记失败 " + chain(thRethrow6));
        }
    }

    private static void rememberTempChat(java.lang.String str, long j, java.lang.String str2, long j2, int i) {
        long jLongOf;
        int iIntOf;
        if (str == null || str.isEmpty()) {
            return;
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap = sTempChatKnown;
        java.lang.Object[] objArr = concurrentHashMap.get(str);
        long jLongOf2 = 0;
        if (j != 0) {
            jLongOf = j;
        } else {
            jLongOf = objArr != null ? longOf(objArr[0]) : 0L;
        }
        java.lang.String strTrim = str2 == null ? "" : str2.trim();
        if (strTrim.isEmpty() || strTrim.equals(str)) {
            strTrim = objArr != null ? strOf(objArr[1]) : "";
        }
        if (j2 > 0) {
            jLongOf2 = j2;
        } else if (objArr != null) {
            jLongOf2 = longOf(objArr[2]);
        }
        /*
         * chatType 有效值：1=单聊 2=群聊 99/100=临时会话。
         * 传 0 或负数（含反序列化出来的 -1 老数据）时，
         * 保留旧值；旧值也无效则退化为 1。
         */
        if (i > 0) {
            iIntOf = i;
        } else {
            iIntOf = objArr != null ? intOf(objArr[3]) : 1;
            if (iIntOf <= 0) {
                iIntOf = 1;
            }
        }
        int iOrderOf = objArr != null ? orderOf(objArr) : -1;
        java.lang.String strPreviewOf = objArr != null ? previewOf(objArr) : "";
        if (objArr != null && longOf(objArr[0]) == jLongOf && strOf(objArr[1]).equals(strTrim) && longOf(objArr[2]) == jLongOf2 && intOf(objArr[3]) == iIntOf) {
            return;
        }
        concurrentHashMap.put(str, new java.lang.Object[]{java.lang.Long.valueOf(jLongOf), strTrim, java.lang.Long.valueOf(jLongOf2), java.lang.Integer.valueOf(iIntOf), java.lang.Integer.valueOf(iOrderOf), strPreviewOf});
        sDataRev++;   /* 数据变了：让快照/plan 缓存失效 */
        saveTempChatKnown();
    }

    /* ===== 临时会话：置顶 / 免打扰（按 peerUid 独立存储，互不影响） ===== */
    private static final java.lang.String TEMP_CHAT_TOP_PREF_KEY = "top_uids";
    private static final java.lang.String TEMP_CHAT_DND_PREF_KEY = "dnd_uids";

    /*
     * 修复"临时会话长按设置无效 / 一个设置牵连所有"：
     *
     * 旧实现两个致命问题：
     *  1) 依赖 appContext()（反射 ActivityThread.currentApplication），
     *     在 Xposed 早期回调里常返回 null → 读取永远为空、写入被静默丢弃，
     *     于是"设置了但没效果"，且每次读都是全空（看起来像全被牵连）。
     *  2) 每次 get 都新建一个 Set，再按顺序覆盖写回，
     *     并发下会互相覆盖（一个操作把另一个的改动冲掉）。
     *
     * 新实现：
     *  - Context 走 Ctx（多路回退 + 主动登记）
     *  - 内存里维护唯一一份 Set，读写都在同一实例上做增删
     *  - SharedPreferences 只作为持久化镜像
     */
    private static final java.util.Map<java.lang.String, java.util.Set<java.lang.String>> sTempChatFlagCache =
            new java.util.concurrent.ConcurrentHashMap<>();

    private static java.util.Set<java.lang.String> tempChatFlags(java.lang.String key) {
        java.util.Set<java.lang.String> cached = sTempChatFlagCache.get(key);
        if (cached != null) {
            return cached;
        }
        java.util.Set<java.lang.String> set = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet<java.lang.String>());
        try {
            android.content.Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c != null) {
                java.lang.String raw = c.getSharedPreferences(TEMP_CHAT_PREF, 0).getString(key, "");
                if (raw != null && !raw.isEmpty()) {
                    for (java.lang.String one : raw.split("\n")) {
                        java.lang.String t = one.trim();
                        if (!t.isEmpty()) {
                            set.add(t);
                        }
                    }
                }
            }
        } catch (java.lang.Throwable ignored) {
        }
        java.util.Set<java.lang.String> prev = sTempChatFlagCache.putIfAbsent(key, set);
        return prev != null ? prev : set;
    }

    private static void saveTempChatFlags(java.lang.String key, java.util.Set<java.lang.String> set) {
        java.util.Set<java.lang.String> live = tempChatFlags(key);
        // 写进同一份缓存集合，避免调用方传入的临时 Set 覆盖别人的改动
        synchronized (live) {
            live.clear();
            synchronized (set) {
                live.addAll(set);
            }
        }
        try {
            android.content.Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c == null) {
                return;
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            synchronized (live) {
                for (java.lang.String one : live) {
                    sb.append(one).append('\n');
                }
            }
            c.getSharedPreferences(TEMP_CHAT_PREF, 0).edit().putString(key, sb.toString()).apply();
        } catch (java.lang.Throwable ignored) {
        }
    }

    @Deprecated
    private static java.util.Set<java.lang.String> loadTempChatFlagsUnused(java.lang.String key) {
        return tempChatFlags(key);
    }

    private static java.util.Set<java.lang.String> loadTempChatFlags(java.lang.String key) {
        return tempChatFlags(key);
    }

    /**
     * 严格键：用于"按会话独立保存设置"的场景。
     *
     * 修复"改一个临时会话的设置，结果牵连全部"：
     * normPeerUid() 会删掉下划线并转小写，而 peerUid 里下划线/大小写都是有效信息，
     *   u_HrAwT3l-_wkGo_s5ythg-w  ->  uhrawt3l-wkgos5ythg-w
     *   u_HRawT3l-_wkGo_s5ythg-w  ->  uhrawt3l-wkgos5ythg-w   ← 撞键
     * 一旦撞键，两个会话就共享同一条置顶/免打扰/未读记录。
     * 这里改用"仅 trim、保持原样"的键，保证一一对应。
     */
    /**
     * 打开某个临时会话的聊天界面。
     *
     * 宿主没有对外暴露的 Intent，这里尝试走它的数据源/跳转入口；
     * 全部失败时静默（不崩溃），由调用方决定是否提示。
     */
    /** 从当前 resumed Activity（反射 ActivityThread）取 */
    private static android.app.Activity findCurrentActivity() {
        try {
            Object act = null;
            Class<?> atCls = Class.forName("android.app.ActivityThread");
            Object at = atCls.getMethod("currentActivityThread").invoke(null);
            try {
                act = atCls.getMethod("currentApplication").invoke(null);
            } catch (Throwable ignored) {}
            if (act instanceof android.app.Activity) {
                return (android.app.Activity) act;
            }
            // currentApplication 是 Application，不是 Activity；遍历其 fragments 由调用方处理
            // 通过.ActivityThread 的 mActivities 拿 resumed activity
            try {
                java.lang.reflect.Field f = atCls.getDeclaredField("mActivities");
                f.setAccessible(true);
                Object arr = f.get(at);
                if (arr instanceof android.util.ArrayMap) {
                    for (Object v : ((android.util.ArrayMap) arr).values()) {
                        try {
                            Object r = de.robv.android.xposed.XposedHelpers.getObjectField(v, "activity");
                            if (r instanceof android.app.Activity) {
                                android.app.Activity a = (android.app.Activity) r;
                                if (!a.isFinishing() && a.hasWindowFocus()) {
                                    return a;
                                }
                                if (act == null) act = a;
                            }
                        } catch (Throwable ignored) {}
                    }
                }
            } catch (Throwable ignored) {}
            return act instanceof android.app.Activity ? (android.app.Activity) act : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 递归取 FragmentManager 里第一个 Fragment（含子 FragmentManager） */
    private static Object firstFragmentIn(Object fm, int depth) {
        if (fm == null || depth > 4) {
            return null;
        }
        try {
            Object list = de.robv.android.xposed.XposedHelpers.callMethod(fm, "getFragments", new Object[0]);
            if (list instanceof java.util.List) {
                for (Object f : (java.util.List) list) {
                    if (f != null) {
                        // 优先返回自身
                        return f;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** 通用：按 uin 打开聊天（chatType 1=好友 2=群），走宿主 AIO 路由 */
    /**
     * 用 peerUid 打开聊天（临时会话专用）。
     *
     * 为什么需要单独一个方法：
     *   openChatByUin 在 uin <= 0 时直接返回 false，
     *   而临时会话的 uin 常常是 0（对方不是好友、内核没回填 uin），
     *   只有 peerUid 是可靠的。于是从临时会话列表点卡片会「点了没反应」。
     *
     * 这里把 peerUid 同时当作 uid 和 uin 字符串传入导航接口
     * —— 宿主可以按 uid 打开会话，uin 只是展示用。
     *
     * @param peerUid 会话的唯一标识（形如 u_xxx 或数字串）
     * @param nick    显示名
     * @param chatType 会话类型（临时会话一般为 1 或 0，传 0 让宿主自判）
     */
    /**
     * 按 peerUid 打开聊天界面。
     *
     * ===== 为什么不用 QRoute / IAIOStarterApi（逆向结论） =====
     *
     * 宿主 AIOStarterApiNtImpl.navigateToAIOActivity 的实现是：
     *   ActivityURIRequest req = new ActivityURIRequest(ctx, "/base/main/aio");
     *   req.c().putInt("key_chat_type", chatType);
     *   req.c().putString("key_peerId", uid);
     *   ...
     *   QRoute.a(req, null);
     *
     * 也就是说它最终靠 QRoute 打开 "/base/main/aio"。而 QRoute 的路由目标
     * 依赖 FragmentActivity 的 NavController；我们调用时传入的是
     * Application context（模块自建 Dialog 挂在 SettingsActivity 上，
     * 而 **moye.wearqq.SettingsActivity extends android.app.Activity**，
     * 没有 NavHostFragment），所以：
     *   1) QRoute 起不来（日志 "QRoute 取不到 IAIOStarterApi 实例" / 无反应）
     *   2) 即便起得来，chatType 传 0 也不是合法值
     * 这就是「临时会话点了不进入」的根因。
     *
     * ===== 正确路径（逆向 MainActivity.onNewIntent 得出） =====
     *
     * MainActivity.onNewIntent 里有一段专门处理外部拉起 AIO：
     *   if (intent.getBooleanExtra("open_chatfragment", false)) {
     *       int chatType = intent.getIntExtra("key_chat_type", -1);
     *       if (chatType < 0) return;                       // 必须 >= 0
     *       String uid  = intent.getStringExtra("key_peerId");
     *       String nick = intent.getStringExtra("key_chat_name");
     *       String uin  = intent.getStringExtra("key_peerUin");   // 注意是 String
     *       if (uid == null || nick == null || uin == null) return;
     *       navController.f(..., c0(uid, chatType, nick, 0, uin, 8), ...);
     *   }
     *
     * 三个要点（之前全踩了）：
     *   1) 必须带 open_chatfragment=true
     *   2) key_peerUin 必须是 **String**，putLong 会取不到 → 提前 return
     *   3) key_chat_name / key_peerUin 都不能为 null
     *
     * 入口用 JumpActivity（exported=true，带 MAINACTIVITY action），
     * 它内部再转到 mainframe.MainActivity.onNewIntent。
     */
    public static boolean openChatByUid(android.content.Context context,
                                        java.lang.String peerUid,
                                        java.lang.String nick,
                                        int chatType) {
        return openChatByUid(context, peerUid, nick, chatType, 0L);
    }

    /**
     * 带 uin 的版本。
     *
     * ===== 为什么必须传真实 uin（修「聊天页不显示头像/真实昵称」）=====
     *
     * MainActivity.onNewIntent 拿到 extras 后调用：
     *     c0(uid, chatType, nick, 0, uin, 8)  →  Bundle
     *     navController.f(R.id.aio, bundle, null)
     *
     * AIO 页面初始化时用 **uin** 去 ContactRepo / 头像服务里查资料
     * （昵称、头像、成员信息都挂在 uin 上）。uin 传 "0" 就查不到任何资料，
     * AIO 只能退化成直接显示 peerUid 那张占位图 —— 表现就是：
     *   顶部标题 = u_xCM3IYic_zshKa-kBc0Z9Q
     *   头像     = 灰底首字/默认头像
     *
     * 之前固定传 "0" 是因为那时还没有可靠的 uin 来源。
     * 现在登记表里存了 [0]=uin，直接用即可。
     */
    public static boolean openChatByUid(android.content.Context context,
                                        java.lang.String peerUid,
                                        java.lang.String nick,
                                        int chatType,
                                        long uin) {
        if (context == null || peerUid == null || peerUid.isEmpty()) {
            com.tencent.qqlitepro.util.Log.w("[会话跳转] 参数无效 uid=" + peerUid);
            return false;
        }
        final String showNick = (nick == null || nick.isEmpty()) ? peerUid : nick;
        /* chatType 合法值 >= 0；0 是"未知/临时"，1 是单聊，2 是群聊 */
        final int useType = chatType >= 0 ? chatType : 1;
        final android.content.Context appCtx = context.getApplicationContext() != null
                ? context.getApplicationContext() : context;

        try {
            android.content.Intent it = new android.content.Intent();
            /*
             * ===== 关键：目标必须是 **MainActivity**，不是 JumpActivity =====
             *
             * 逆向 JumpActivity.onCreate 确认它只是中转：
             *     if (InitApplication.b != null) { PluginManager.enter(...) }
             *     else { IMainFrameApi.startMainActivity(this, getIntent()); finish(); }
             *
             * 而 MainFrameApiImpl.startMainActivity 的实现是：
             *     Intent i = new Intent(ctx, MainActivity.class);
             *     i.setAction(src.getAction());
             *     i.putExtras(src.getExtras());
             *     ctx.startActivity(i);
             *
             * 也就是说 extras 会被完整转发给 MainActivity —— 但**只走 onCreate**！
             * 而 MainActivity 里处理 open_chatfragment 的代码在 **onNewIntent**，
             * onCreate 完全不看这些 extra。所以：
             *   · 应用冷启动时点临时会话 → 走 onCreate → extra 被忽略 → 进不去
             *     这就是「临时会话点了不进入」的最后一个原因
             *
             * 正确做法：直接拉起 MainActivity，并带
             *   FLAG_ACTIVITY_SINGLE_TOP + CLEAR_TOP
             * 让它复用已有实例，从而走 **onNewIntent** 那条分支。
             */
            it.setClassName(appCtx, "com.tencent.qqnt.watch.mainframe.MainActivity");
            it.setAction("com.tencent.qqnt.watch.action.MAINACTIVITY");
            /* 逆向 MainActivity.onNewIntent 的三个硬性条件 */
            it.putExtra("open_chatfragment", true);
            it.putExtra("key_peerId", peerUid);
            it.putExtra("key_chat_name", showNick);
            /*
             * 必须是 String（onNewIntent 用 getStringExtra 读），
             * 但值要是**真实 uin**，否则 AIO 查不到昵称/头像资料。
             */
            it.putExtra("key_peerUin", String.valueOf(uin > 0 ? uin : 0L));
            it.putExtra("key_chat_type", useType);
            it.putExtra("tab_index", 0);
            it.putExtra("entrance", 6);
            /*
             * MainActivity 在 manifest 里是 launchMode="singleTask"，
             * 只要进程里已有实例（正常情况下一定有，因为用户是从
             * 会话列表/设置页点进来的），startActivity 就会复用该实例
             * 并回调 **onNewIntent** —— 正是我们需要的分支。
             *
             * 若进程是刚被拉起的（极少数：通知栏直接点进临时会话），
             * MainActivity 还没有实例，此时会走 onCreate 而忽略 extras，
             * 表现为"进了主界面但没进聊天"。下面的 fallback 处理这种情况：
             * 延迟 600ms 再发一次，此时 MainActivity 一定已经建好，
             * 第二次走 singleTask 的 onNewIntent 就能进聊天。
             */
            it.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK);
            appCtx.startActivity(it);
            com.tencent.qqlitepro.util.Log.i("[会话跳转] 已发起 uid=" + peerUid
                    + " nick=" + showNick + " uin=" + uin + " chatType=" + useType);

            /* 兜底重发：仅在 MainActivity 尚未创建时才有实际作用 */
            final android.content.Context ctx2 = appCtx;
            final android.content.Intent it2 =
                    new android.content.Intent(it);
            try {
                new android.os.Handler(android.os.Looper.getMainLooper())
                        .postDelayed(new Runnable() {
                            @Override public void run() {
                                try {
                                    ctx2.startActivity(it2);
                                } catch (Throwable ignored) {
                                }
                            }
                        }, 600L);
            } catch (Throwable ignored) {
            }
            return true;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("[会话跳转] 失败 " + chain(th));
            return false;
        }
    }

    public static boolean openChatByUin(android.content.Context context, long uin, java.lang.String nick, int chatType) {
        if (context == null || uin <= 0) {
            return false;
        }
        try {
            android.content.Context app = context.getApplicationContext() != null
                    ? context.getApplicationContext() : context;
            java.lang.Class<?> apiCls = cls("com.tencent.qqnt.aio.adapter.api.IAIOStarterApi");
            if (apiCls != null) {
                java.lang.Object api = invokeQRouteApi(apiCls);
                if (api != null) {
                    for (java.lang.reflect.Method m : api.getClass().getMethods()) {
                        if (!"navigateToAIOActivity".equals(m.getName())) continue;
                        Class<?>[] ps = m.getParameterTypes();
                        if (ps.length == 7 && ps[0] == android.content.Context.class
                                && ps[1] == Integer.TYPE && ps[2] == java.lang.String.class
                                && ps[3] == java.lang.String.class && ps[4] == Integer.TYPE
                                && ps[5] == Long.TYPE && ps[6] == android.os.Bundle.class) {
                            m.setAccessible(true);
                            m.invoke(api, app, Integer.valueOf(chatType),
                                    String.valueOf(uin),
                                    nick == null || nick.isEmpty() ? String.valueOf(uin) : nick,
                                    Integer.valueOf(0), Long.valueOf(uin), null);
                            return true;
                        }
                    }
                }
            }
            // 兜底：直接实现类
            java.lang.Class<?> implCls = cls("com.tencent.qqnt.aio.adapter.api.impl.AIOStarterApiNtImpl");
            if (implCls != null) {
                java.lang.reflect.Constructor<?> c = implCls.getDeclaredConstructor();
                c.setAccessible(true);
                java.lang.Object impl = c.newInstance();
                for (java.lang.reflect.Method m : implCls.getMethods()) {
                    if ("navigateToAIOActivity".equals(m.getName()) && m.getParameterTypes().length == 7) {
                        m.setAccessible(true);
                        m.invoke(impl, app, Integer.valueOf(chatType),
                                String.valueOf(uin),
                                nick == null || nick.isEmpty() ? String.valueOf(uin) : nick,
                                Integer.valueOf(0), Long.valueOf(uin), null);
                        return true;
                    }
                }
            }
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("打开聊天失败 " + chain(th));
        }
        return false;
    }

    /**
     * 打开临时会话的聊天界面（宿主原生 AIO）。
     *
     * 逆向自宿主 com.tencent.qqnt.aio.adapter.api.impl.AIOStarterApiNtImpl：
     *   navigateToAIOActivity(context, chatType, uid, nick, routeFlags, uin, bundle)
     *   内部 -> ActivityURIRequest(context, "/base/main/aio") + QRoute
     * 参数：chatType 1=好友(临时会话属此类) 2=群；uid 用 peerUid；uin 用 peerUin。
     * 优先用 QRoute 反射调用宿主实现，失败再退化到显式构造的 Uri 路由。
     */
    /**
     * 打开临时会话聊天界面。
     * 逆向：WatchRecentItemBuilder$listener$1.b(item) =
     *   WatchPicElementExtKt.c0(item.d=peerUid, item.c=chatType, nick, 0, uin, 8) 得 bundle
     *   → NavHostFragment.findNavController(WatchFragment).navigate(2114519145, bundle)
     * 我们用捕获的 ChatListFragment 实例（UiPatcher hook onCreate）拿 NavController，
     * 自己构造同样的 bundle 后 navigate —— 与宿主点击行为一致。
     */
    public static boolean openTempChatSession(android.content.Context context, java.lang.String peerUid) {
        if (context == null || peerUid == null || peerUid.isEmpty()) {
            return false;
        }
        try {
            Object[] entry = tempChatKnownEntry(peerUid);
            String nickPre = nick0(entry);
            Object frag = com.tencent.qqlitepro.hook.UiPatcher.chatListFragment();
            if (frag == null) {
                /* 兜底：用主列表 RecyclerView 的 Activity → decorView → Navigation.findNavController */
                android.app.Activity act = null;
                try {
                    Object rv = com.tencent.qqlitepro.hook.ChatCardInjector.mainRecyclerView();
                    if (rv instanceof android.view.View) {
                        android.content.Context c = ((android.view.View) rv).getContext();
                        while (c instanceof android.content.ContextWrapper) {
                            if (c instanceof android.app.Activity) { act = (android.app.Activity) c; break; }
                            c = ((android.content.ContextWrapper) c).getBaseContext();
                        }
                    }
                } catch (Throwable ignored) {}
                if (act == null) {
                    act = findCurrentActivity();
                }
                if (act != null && act.getWindow() != null) {
                    /* 关键：findNavController 必须传 NavHost 树内的 View。
                     * 主列表 RecyclerView 就在 NavHost 的 fragment 布局里——用它。 */
                    android.view.View probe = null;
                    try {
                        Object rv = com.tencent.qqlitepro.hook.ChatCardInjector.mainRecyclerView();
                        if (rv instanceof android.view.View) {
                            probe = (android.view.View) rv;
                        }
                    } catch (Throwable ignored) {}
                    if (probe == null) {
                        probe = act.getWindow().getDecorView();
                    }
                    Class<?> navCls = clsQuiet("androidx.navigation.Navigation");
                    com.tencent.qqlitepro.util.Log.i("临时会话: 兜底 Navigation 类=" + navCls);
                    if (navCls != null) {
                        for (java.lang.reflect.Method m : navCls.getDeclaredMethods()) {
                            if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                            Class<?>[] ps = m.getParameterTypes();
                            if (ps.length == 1 && android.view.View.class.isAssignableFrom(ps[0])
                                    && m.getReturnType().getName().equals("androidx.navigation.NavController")) {
                                try {
                                    m.setAccessible(true);
                                    Object nc = m.invoke(null, probe);
                                    if (nc != null) {
                                        com.tencent.qqlitepro.util.Log.i("临时会话: Navigation.findNavController 成功 m=" + m.getName() + " probe=" + (probe == null ? "decor" : probe.getClass().getSimpleName()));
                                        // 直接走 navigate
                                        return navNavigate(nc, peerUid, entry, nickPre);
                                    }
                                } catch (Throwable t) {
                                    com.tencent.qqlitepro.util.Log.i("临时会话: findNavController(decor) 异常: " + t);
                                }
                            }
                        }
                    }
                }
                com.tencent.qqlitepro.util.Log.w("临时会话: ChatListFragment 实例未捕获且 decor 路径失败");
                return false;
            }
            long uin = entry != null ? longOf(entry[0]) : 0L;
            String nick = nickPre;
            if (nick != null) {
                nick = nick.replace("（临时会话）", "").replace("(临时会话)", "").trim();
            }
            if (nick == null || nick.isEmpty()) {
                nick = peerUid;
            }
            android.os.Bundle bundle = new android.os.Bundle();
            bundle.putString("key_bundle_peer_id", peerUid);
            bundle.putInt("key_bundle_chat_type", 1);
            bundle.putString("key_bundle_chat_nick", nick);
            if (uin > 0) {
                bundle.putString("key_bundle_chat_uin", String.valueOf(uin));
            }
            // NavHostFragment.findNavController(fragment) → navigate(2114519145, bundle)
            Class<?> navHostCls = cls("androidx.navigation.fragment.NavHostFragment");
            Object navController = null;
            try {
                navController = de.robv.android.xposed.XposedHelpers.callStaticMethod(
                        navHostCls, "findNavController", frag);
            } catch (Throwable t1) {
                for (java.lang.reflect.Method m : navHostCls.getDeclaredMethods()) {
                    if (!java.lang.reflect.Modifier.isStatic(m.getModifiers())) continue;
                    Class<?>[] ps = m.getParameterTypes();
                    if (ps.length == 1 && ps[0].isInstance(frag)
                            && m.getReturnType().getName().equals("androidx.navigation.NavController")) {
                        m.setAccessible(true);
                        navController = m.invoke(null, frag);
                        break;
                    }
                }
            }
            if (navController == null) {
                com.tencent.qqlitepro.util.Log.w("临时会话: findNavController 失败");
                return false;
            }
            boolean navigated = false;
            // navigate(int, Bundle, NavOptions) —— 混淆后可能叫 f/n/a，按签名遍历
            for (java.lang.reflect.Method m : navController.getClass().getDeclaredMethods()) {
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 3 && ps[0] == Integer.TYPE
                        && ps[1] == android.os.Bundle.class
                        && ps[2] != null && ps[2].getName().endsWith("NavOptions")) {
                    m.setAccessible(true);
                    m.invoke(navController, Integer.valueOf(2114519145), bundle, null);
                    navigated = true;
                    break;
                }
            }
            if (!navigated) {
                for (java.lang.reflect.Method m : navController.getClass().getMethods()) {
                    Class<?>[] ps = m.getParameterTypes();
                    if (ps.length == 2 && ps[0] == Integer.TYPE && ps[1] == android.os.Bundle.class) {
                        m.setAccessible(true);
                        m.invoke(navController, Integer.valueOf(2114519145), bundle);
                        navigated = true;
                        break;
                    }
                    if (ps.length == 3 && ps[0] == Integer.TYPE
                            && ps[1] == android.os.Bundle.class
                            && ps[2] != null && ps[2].getName().endsWith("NavOptions")) {
                        m.setAccessible(true);
                        m.invoke(navController, Integer.valueOf(2114519145), bundle, null);
                        navigated = true;
                        break;
                    }
                }
            }
            if (navigated) {
                com.tencent.qqlitepro.util.Log.i("临时会话: navigate(2114519145) 成功 uid=" + peerUid);
                return true;
            }
            com.tencent.qqlitepro.util.Log.w("临时会话: navigate 方法未匹配 nav=" + navController.getClass().getName());
            return false;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 打开会话失败 " + chain(th));
        }
        return false;
    }

    private static String nick0(Object[] entry) {
        if (entry == null) return "";
        String n = strOf(entry[1]);
        if (n != null) n = n.replace("（临时会话）", "").replace("(临时会话)", "").trim();
        return n == null || n.isEmpty() ? "" : n;
    }

    /** 用拿到的 NavController 执行 navigate(2114519145, bundle) */
    private static boolean navNavigate(Object navController, String peerUid, Object[] entry, String nick) {
        try {
            long uin = entry != null ? longOf(entry[0]) : 0L;
            android.os.Bundle bundle = new android.os.Bundle();
            bundle.putString("key_bundle_peer_id", peerUid);
            bundle.putInt("key_bundle_chat_type", 1);
            bundle.putString("key_bundle_chat_nick", nick == null || nick.isEmpty() ? peerUid : nick);
            if (uin > 0) {
                bundle.putString("key_bundle_chat_uin", String.valueOf(uin));
            }
            for (java.lang.reflect.Method m : navController.getClass().getDeclaredMethods()) {
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 3 && ps[0] == Integer.TYPE
                        && ps[1] == android.os.Bundle.class
                        && ps[2] != null && ps[2].getName().endsWith("NavOptions")) {
                    m.setAccessible(true);
                    m.invoke(navController, Integer.valueOf(2114519145), bundle, null);
                    com.tencent.qqlitepro.util.Log.i("临时会话: navigate(2114519145) 成功 uid=" + peerUid);
                    return true;
                }
            }
            for (java.lang.reflect.Method m : navController.getClass().getMethods()) {
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 3 && ps[0] == Integer.TYPE
                        && ps[1] == android.os.Bundle.class
                        && ps[2] != null && ps[2].getName().endsWith("NavOptions")) {
                    m.setAccessible(true);
                    m.invoke(navController, Integer.valueOf(2114519145), bundle, null);
                    com.tencent.qqlitepro.util.Log.i("临时会话: navigate(2114519145) 成功(公开) uid=" + peerUid);
                    return true;
                }
            }
            com.tencent.qqlitepro.util.Log.w("临时会话: navigate 方法未匹配 nav=" + navController.getClass().getName());
            return false;
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("临时会话: navigate 异常 " + chain(th));
            return false;
        }
    }

    /** 会话列表时间格式：今天 HH:mm / 昨天 / MM/dd */
    public static java.lang.String formatChatTime(long ms) {
        try {
            if (ms <= 0) return "";
            if (ms < 100000000000L) ms *= 1000L;
            long now = java.lang.System.currentTimeMillis();
            java.util.Calendar a = java.util.Calendar.getInstance();
            java.util.Calendar b = java.util.Calendar.getInstance();
            a.setTimeInMillis(now);
            b.setTimeInMillis(ms);
            boolean sameDay = a.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR)
                    && a.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR);
            if (sameDay) {
                return new java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
                        .format(new java.util.Date(ms));
            }
            java.util.Calendar y = java.util.Calendar.getInstance();
            y.setTimeInMillis(now - 86400000L);
            if (y.get(java.util.Calendar.YEAR) == b.get(java.util.Calendar.YEAR)
                    && y.get(java.util.Calendar.DAY_OF_YEAR) == b.get(java.util.Calendar.DAY_OF_YEAR)) {
                return "昨天";
            }
            return new java.text.SimpleDateFormat("MM/dd", java.util.Locale.getDefault())
                    .format(new java.util.Date(ms));
        } catch (Throwable t) {
            return "";
        }
    }

    /** 反射安全设 int（字段不存在时静默跳过） */
    private static final java.lang.reflect.InvocationHandler NOOP_HANDLER =
            new java.lang.reflect.InvocationHandler() {
                @Override
                public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                    Class<?> rt = m.getReturnType();
                    if (rt == Boolean.TYPE) return Boolean.FALSE;
                    if (rt == Integer.TYPE) return Integer.valueOf(0);
                    if (rt == Long.TYPE) return Long.valueOf(0L);
                    if (rt == Float.TYPE) return Float.valueOf(0f);
                    if (rt == Double.TYPE) return Double.valueOf(0d);
                    return null;
                }
            };

    /** 异步回调捕获的消息列表 */
    private static volatile java.util.List<?> sPendingMsgs;

    /** 任意回调接口的 Proxy（宿主 checkNotNullParameter 不能收 null） */
    private static Object makeCallbackProxy(Class<?> iface) {
        try {
            return java.lang.reflect.Proxy.newProxyInstance(
                    iface.getClassLoader(), new Class<?>[]{iface}, new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                            try {
                                if (args != null) {
                                    for (Object a : args) {
                                        if (a instanceof java.util.List) {
                                            sPendingMsgs = (java.util.List<?>) a;
                                            break;
                                        }
                                    }
                                }
                            } catch (Throwable ignored) {}
                            Class<?> rt = m.getReturnType();
                            if (rt == Boolean.TYPE) return Boolean.FALSE;
                            if (rt == Integer.TYPE) return Integer.valueOf(0);
                            if (rt == Long.TYPE) return Long.valueOf(0L);
                            return null;
                        }
                    });
        } catch (Throwable t) {
            return null;
        }
    }

    public static void safeSetIntField(Object obj, String name, int v) {
        try { de.robv.android.xposed.XposedHelpers.setIntField(obj, name, v); } catch (Throwable ignored) {}
    }

    /** 反射安全设 long */
    public static void safeSetLongField(Object obj, String name, long v) {
        try { de.robv.android.xposed.XposedHelpers.setLongField(obj, name, v); } catch (Throwable ignored) {}
    }

    /** 通过 QRoute 取得 API 实现（反射封装） */
    private static java.lang.Object invokeQRouteApi(java.lang.Class<?> apiCls) {
        try {
            java.lang.Class<?> qroute = cls("com.tencent.mobileqq.qroute.QRoute");
            if (qroute == null) {
                return null;
            }
            java.lang.reflect.Method m = qroute.getMethod("api", java.lang.Class.class);
            m.setAccessible(true);
            return m.invoke(null, apiCls);
        } catch (java.lang.Throwable ignored) {
        }
        return null;
    }

    /** 临时会话总数（供汇总卡片展示） */
    /**
     * 群消息统计（近 N 天）：内核 getMsgs 拉取后按发送者聚合。
     * 逆向链路：KernelServiceUtil.c() = IMsgService，
     * getMsgs(Contact, startMsgId=0, count, order=true, IKernelGetMsgsCallback)
     */
    public static GroupMsgStats groupMsgStats(long groupUin, int days) {
        return groupMsgStats(groupUin, days, null);
    }

    /**
     * 群消息统计（分页拉取，带进度回调，覆盖全部消息类型）。
     *
     * 旧实现只取 800 条（getMsgs(contact,0,800,true,cb)），活跃群一天就超过 800 条，
     * 导致统计数量偏低；且没有进度反馈，用户以为卡死。
     *
     * 新实现：从最新消息开始按 800 条/页向后翻页，直到：
     *   - 消息时间早于统计起点，或
     *   - 连续两页没有新消息（到底），或
     *   - 达到安全上限（避免超大群无限拉取）
     */
    public static GroupMsgStats groupMsgStats(long groupUin, int days, StatsProgress progress) {
        GroupMsgStats st = new GroupMsgStats();
        st.days = days;
        long t0 = java.lang.System.currentTimeMillis();
        try {
            Object svc = kernelMsgService();
            if (svc == null) {
                st.error = "内核消息服务不可用";
                return st;
            }
            /*
             * 优先拿「原生 IKernelMsgService」而不是 MsgService 包装类：
             * 包装类的实现方法名被混淆（A/B/E1…），反射定位极不稳定；
             * 原生接口方法名固定（getMsgs / getMsgsBySeqAndCount），最可靠。
             */
            try {
                Object nativeSvc = nativeKernelMsgService();
                if (nativeSvc != null) {
                    svc = nativeSvc;
                    com.tencent.qqlitepro.util.Log.i("消息统计: 使用原生 IKernelMsgService");
                }
            } catch (Throwable ignored) {
            }
            Class<?> contactCls = cls("com.tencent.qqnt.kernel.nativeinterface.Contact");
            final Class<?> cbCls = cls("com.tencent.qqnt.kernel.nativeinterface.IMsgOperateCallback");
            if (contactCls == null || cbCls == null) {
                st.error = "内核接口不可用";
                return st;
            }
            final Object contact = contactCls.newInstance();
            safeSetIntField(contact, "chatType", 2);
            safeSetLongField(contact, "peerUin", groupUin);
            safeSetLongField(contact, "peerId", groupUin);
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "peerUid", String.valueOf(groupUin));
            } catch (Throwable ignored) {}
            try {
                de.robv.android.xposed.XposedHelpers.setObjectField(contact, "guildId", "");
            } catch (Throwable ignored) {}

            /*
             * 方法探测：同时扫 getMethods()（含继承，接口方法名不混淆）
             * 与 getDeclaredMethods()（实现类，名字可能被混淆），
             * getMsgsBySeqAndCount 按参数签名识别，不依赖方法名。
             */
            java.lang.reflect.Method getMsgs = null;
            java.lang.reflect.Method getMsgsBySeq = null;
            java.util.List<java.lang.reflect.Method> scan = new java.util.ArrayList<>();
            try {
                for (java.lang.reflect.Method mm : svc.getClass().getMethods()) {
                    scan.add(mm);
                }
            } catch (Throwable ignored) {}
            try {
                for (java.lang.reflect.Method mm : svc.getClass().getDeclaredMethods()) {
                    scan.add(mm);
                }
            } catch (Throwable ignored) {}
            for (java.lang.reflect.Method m : scan) {
                String mn = m.getName();
                Class<?>[] ps = m.getParameterTypes();
                if ("getMsgs".equals(mn) && ps.length == 5 && ps[0] == contactCls
                        && ps[1] == Long.TYPE && ps[2] == Integer.TYPE
                        && ps[3] == Boolean.TYPE) {
                    getMsgs = m;
                } else if (ps.length == 6 && ps[0] == contactCls
                        && ps[1] == Long.TYPE && ps[2] == Integer.TYPE
                        && ps[3] == Boolean.TYPE && ps[4] == Boolean.TYPE
                        && ps[5].getName().endsWith("Callback")) {
                    getMsgsBySeq = m;
                }
            }
            if (getMsgs == null && getMsgsBySeq == null) {
                st.error = "getMsgs / getMsgsBySeqAndCount 均未找到";
                return st;
            }
            if (getMsgs != null) {
                getMsgs.setAccessible(true);
            }
            if (getMsgsBySeq != null) {
                getMsgsBySeq.setAccessible(true);
            }
            com.tencent.qqlitepro.util.Log.i("消息统计: 采用 "
                    + (getMsgsBySeq != null ? "getMsgsBySeqAndCount(seq 分页)" : "getMsgs(msgId 分页)")
                    + " 方式拉取");

            /*
             * 统计区间（按用户指定规则）：
             *   起点 = 点击这一刻往前推 N 天那天的 00:00:00
             *   终点 = 点击这一刻（截到秒）
             * 例：11-28 15:30:42 点开始、N=7
             *   → 11-21 00:00:00 ~ 11-28 15:30:42
             */
            final long[] range = statsTimeRange(days);
            final long cutoffMs = range[0];
            st.startMs = range[0];
            st.endMs = range[1];
            java.util.HashMap<String, Integer> bySender = new java.util.HashMap<String, Integer>();
            java.util.HashMap<String, String> nameBySender = new java.util.HashMap<String, String>();
            java.util.HashSet<String> seen = new java.util.HashSet<String>();
            java.util.HashSet<Integer> msgTypes = new java.util.HashSet<Integer>();

            /*
             * 优先使用宿主的"按序号范围"查询（getMsgsBySeqRange），
             * 比 getMsgs 逐页翻查快得多，且能一次覆盖较长的时间区间。
             */
            java.lang.reflect.Method byRange = null;
            java.lang.reflect.Method seqRange = null;
            for (java.lang.reflect.Method m : svc.getClass().getDeclaredMethods()) {
                String nm = m.getName();
                Class<?>[] ps = m.getParameterTypes();
                if (nm.equals("getMsgsBySeqRange") && ps.length == 4
                        && ps[0] == contactCls && ps[1] == Long.TYPE && ps[2] == Long.TYPE) {
                    byRange = m;
                }
                if (nm.equals("getFirstUnreadMsgSeq") && ps.length == 2
                        && ps[0] == contactCls) {
                    seqRange = m;
                }
            }

            /* 每页条数刻意取小，让 UI 每秒都能看到"已加载"增长 */
            /*
             * 每组 200 条：消息量大（上千上万）时组数可控，
             * 加载到"首次越过统计截止零点"的那一组为止，
             * 组内逐条判断时间（越过零点的仍计入之前天数），保证命中数精确。
             */
            final int PAGE = 200;
            final int MAX_PAGES = 250;         /* 安全上限：最多 50000 条 */
            sStatsFetched = 0;
            sStatsHits = 0;
            sStatsStartAt = java.lang.System.currentTimeMillis();
            sStatsDoneAt = 0L;
            sStatsCutoffMs = cutoffMs;
            sStatsOldestMs = java.lang.System.currentTimeMillis();
            sStatsNewestMs = 0L;
            sStatsRunning = true;
            long anchorMsgId = 0L;             /* 0 = 从最新开始 */
            long anchorSeq = 0L;               /* 0 = 从最新开始（seq 分页用） */
            boolean useSeq = getMsgsBySeq != null;   /* 优先用 seq 分页 */
            /* seq=0 内核返回空列表（已实测），必须先取真实最新 seq */
            if (useSeq) {
                long latest = fetchLatestSeq(svc, contact);
                if (latest > 0) {
                    anchorSeq = latest;
                } else {
                    useSeq = false;
                    com.tencent.qqlitepro.util.Log.w(
                            "消息统计: 拿不到最新 seq，降级到 getMsgs(msgId 分页)");
                }
            }
            long lastOldestTime = 0L;
            int page = 0;
            boolean reachEnd = false;

            /* 估算：近 N 天，按每小时 120 条粗估，给用户一个"预计加载时间" */
            int estimated = Math.max(PAGE, Math.min(MAX_PAGES * PAGE, days * 24 * 120));
            sStatsEstimated = estimated;

            /* 说明：getMsgsBySeqRange 在部分机型返回空，已移除；
             * 统一走 getMsgs 逐页推进（每页 100 条，UI 每秒可见增长）。 */


            boolean crossedCutoff = false;
            while (page < MAX_PAGES && !reachEnd) {
                page++;
                final java.util.List<?>[] box = new java.util.List<?>[1];
                final Object[] rawBox = new Object[1];
                final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
                Object cb = java.lang.reflect.Proxy.newProxyInstance(cbCls.getClassLoader(),
                        new Class<?>[]{cbCls},
                        new java.lang.reflect.InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                                try {
                                    if (args != null) {
                                        for (Object a : args) {
                                            if (a instanceof java.util.List) {
                                                box[0] = (java.util.List<?>) a;
                                                rawBox[0] = a;
                                                break;
                                            }
                                            if (a != null && a.getClass().isArray()) {
                                                rawBox[0] = a;
                                            }
                                        }
                                    }
                                } catch (Throwable ignored) {}
                                latch.countDown();
                                Class<?> rt = m.getReturnType();
                                if (rt == Boolean.TYPE) return Boolean.FALSE;
                                if (rt == Integer.TYPE) return Integer.valueOf(0);
                                if (rt == Long.TYPE) return Long.valueOf(0L);
                                return null;
                            }
                        });
                try {
                    if (useSeq && getMsgsBySeq != null) {
                        getMsgsBySeq.invoke(svc, contact, Long.valueOf(anchorSeq),
                                Integer.valueOf(PAGE), Boolean.TRUE, Boolean.TRUE, cb);
                    } else {
                        getMsgs.invoke(svc, contact, Long.valueOf(anchorMsgId),
                                Integer.valueOf(PAGE), Boolean.TRUE, cb);
                    }
                } catch (Throwable t) {
                    st.error = "拉取失败：" + chain(t);
                    break;
                }
                /* 单页 6s：20s 会让一次超时卡死整个统计 */
                latch.await(6, java.util.concurrent.TimeUnit.SECONDS);

                java.util.List<?> msgs = box[0];
                if (msgs == null && rawBox[0] != null) {
                    try {
                        int n = java.lang.reflect.Array.getLength(rawBox[0]);
                        java.util.ArrayList<Object> tmp = new java.util.ArrayList<Object>();
                        for (int i = 0; i < n; i++) {
                            tmp.add(java.lang.reflect.Array.get(rawBox[0], i));
                        }
                        msgs = tmp;
                    } catch (Throwable ignored) {}
                }
                if (msgs == null || msgs.isEmpty()) {
                    reachEnd = true;
                    break;
                }

                long oldestThisPage = Long.MAX_VALUE;
                long oldestMsgId = 0L;
                long oldestSeq = Long.MAX_VALUE;
                int added = 0;

                for (Object msg : msgs) {
                    if (msg == null) continue;
                    try {
                        long msgTime = 0;
                        try { msgTime = de.robv.android.xposed.XposedHelpers.getLongField(msg, "msgTime"); } catch (Throwable ignored) {}
                        if (msgTime <= 0) {
                            try { msgTime = de.robv.android.xposed.XposedHelpers.getLongField(msg, "time"); } catch (Throwable ignored) {}
                        }
                        if (msgTime <= 0) continue;
                        long ms = msgTime < 100000000000L ? msgTime * 1000L : msgTime;
                        if (ms < oldestThisPage) {
                            oldestThisPage = ms;
                        }
                        try {
                            long sq = de.robv.android.xposed.XposedHelpers.getLongField(msg, "msgSeq");
                            if (sq > 0 && sq < oldestSeq) {
                                oldestSeq = sq;
                            }
                        } catch (Throwable ignored) {}
                        try {
                            long id = de.robv.android.xposed.XposedHelpers.getLongField(msg, "msgId");
                            if (id != 0 && (oldestMsgId == 0 || id < oldestMsgId)) {
                                oldestMsgId = id;
                            }
                        } catch (Throwable ignored) {}

                        /* 统计全部消息类型（不做类型过滤，确保完整性） */
                        try {
                            int mt = de.robv.android.xposed.XposedHelpers.getIntField(msg, "msgType");
                            msgTypes.add(Integer.valueOf(mt));
                        } catch (Throwable ignored) {}

                        if (ms < cutoffMs) continue;
                        /* 上限：不统计点击之后的未来消息（时钟漂移容忍 1 天） */
                        if (ms > range[1] + 86400000L) continue;

                        /* 优先取数字 senderUin（可直接当 QQ 号用，头像也能加载） */
                        String key = null;
                        try {
                            long su = de.robv.android.xposed.XposedHelpers.getLongField(msg, "senderUin");
                            if (su > 0L) {
                                key = String.valueOf(su);
                            }
                        } catch (Throwable ignored) {}
                        if (key == null || key.isEmpty()) {
                            try {
                                Object uidObj = de.robv.android.xposed.XposedHelpers.getObjectField(msg, "senderUid");
                                if (uidObj != null) {
                                    key = String.valueOf(uidObj);
                                }
                            } catch (Throwable ignored) {}
                        }
                        String nm = null;
                        try { nm = (String) de.robv.android.xposed.XposedHelpers.getObjectField(msg, "sendMemberName"); } catch (Throwable ignored) {}
                        if (nm == null || nm.isEmpty()) {
                            try { nm = (String) de.robv.android.xposed.XposedHelpers.getObjectField(msg, "sendNickName"); } catch (Throwable ignored) {}
                        }
                        if (key == null || key.isEmpty() || "0".equals(key)) continue;
                        String uniq = key + "|" + msgTime;
                        if (!seen.add(uniq)) continue;

                        Integer c = bySender.get(key);
                        bySender.put(key, Integer.valueOf(c == null ? 1 : c.intValue() + 1));
                        if (!nameBySender.containsKey(key)) {
                            nameBySender.put(key, nm == null || nm.isEmpty() ? key : nm);
                        }
                        st.total++;
                        added++;
                    } catch (Throwable ignored) {}
                }

                st.fetched += msgs.size();
                sStatsFetched = st.fetched;
                try {
                    if (oldestThisPage != Long.MAX_VALUE) {
                        if (sStatsOldestMs <= 0 || oldestThisPage < sStatsOldestMs) {
                            sStatsOldestMs = oldestThisPage;
                        }
                        if (sStatsNewestMs <= 0 || oldestThisPage > sStatsNewestMs) {
                            sStatsNewestMs = oldestThisPage;
                        }
                    }
                } catch (Throwable ignored) {}
                sStatsFetched = st.fetched;
                sStatsHits = (int) st.total;

                /* 进度回报 */
                if (progress != null) {
                    try {
                        progress.onProgress(st.fetched, (int) st.total, estimated,
                                java.lang.System.currentTimeMillis() - t0);
                    } catch (Throwable ignored) {}
                }

                /*
                 * 本组最老消息已越过截止零点：
                 * 组内消息仍要逐条统计（早于 cutoff 的丢弃），
                 * 但下一组不再拉取 —— 这就是"首次超过统计范围时停止加载"。
                 */
                if (oldestThisPage != Long.MAX_VALUE && oldestThisPage < cutoffMs) {
                    reachEnd = true;
                    crossedCutoff = true;
                }
                /* 本页没有新增（说明到底或重复） */
                if (added == 0 || msgs.size() < PAGE) {
                    reachEnd = true;
                    break;
                }
                /* 已越过截止零点：本组统计完毕，不再拉取下一组 */
                if (crossedCutoff) {
                    reachEnd = true;
                    break;
                }
                /* 用本页最老消息的 msgId 作为下一页锚点 */
                if (oldestMsgId == 0L) {
                    reachEnd = true;
                    break;
                }
                if (useSeq) {
                    if (oldestSeq == Long.MAX_VALUE || oldestSeq <= 0) {
                        reachEnd = true;
                        break;
                    }
                    if (anchorSeq > 0 && oldestSeq >= anchorSeq) {
                        reachEnd = true;
                        break;
                    }
                    anchorSeq = oldestSeq - 1;
                } else {
                    anchorMsgId = oldestMsgId;
                }
                if (lastOldestTime != 0 && oldestThisPage >= lastOldestTime) {
                    reachEnd = true;
                    break;
                }
                lastOldestTime = oldestThisPage;
            }

            sStatsRunning = false;
            sStatsDoneAt = java.lang.System.currentTimeMillis();
            st.estimatedTotal = st.fetched;
            st.msgTypeCount = msgTypes.size();
            st.costMs = java.lang.System.currentTimeMillis() - t0;

            if (st.total == 0) {
                st.error = "所选时间范围内没有消息";
                return st;
            }
            java.util.ArrayList<java.util.Map.Entry<String, Integer>> sorted =
                    new java.util.ArrayList<java.util.Map.Entry<String, Integer>>(bySender.entrySet());
            java.util.Collections.sort(sorted, new java.util.Comparator<java.util.Map.Entry<String, Integer>>() {
                @Override
                public int compare(java.util.Map.Entry<String, Integer> a,
                                   java.util.Map.Entry<String, Integer> b) {
                    return Integer.compare(b.getValue().intValue(), a.getValue().intValue());
                }
            });
            int limit = Math.min(30, sorted.size());
            for (int i = 0; i < limit; i++) {
                java.util.Map.Entry<String, Integer> e = sorted.get(i);
                String k = e.getKey();
                st.rank.add(new String[]{nameBySender.get(k), String.valueOf(e.getValue()), k});
            }
            return st;
        } catch (Throwable t) {
            st.error = "统计异常 " + chain(t);
            return st;
        }
    }

    /* ==================== 个性签名（逆向：IKernelProfileService.setLongNick） ==================== */

    /** 设置个性签名。成功返回 null，失败返回错误信息。 */
    public static String setLongNick(String text) {
        try {
            Object svc = profileService();
            if (svc == null) {
                return "内核 ProfileService 不可用";
            }
            Class<?> cbCls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            final int[] code = {-999};
            final String[] err = {""};
            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(cbCls.getClassLoader(),
                    new Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                            if ("onResult".equals(m.getName()) && args != null && args.length >= 2) {
                                code[0] = args[0] instanceof Integer ? (Integer) args[0] : -1;
                                err[0] = args[1] == null ? "" : String.valueOf(args[1]);
                                latch.countDown();
                            }
                            return null;
                        }
                    });
            java.lang.reflect.Method set = null;
            for (java.lang.reflect.Method m : svc.getClass().getDeclaredMethods()) {
                if (m.getName().equals("setLongNick") && m.getParameterTypes().length == 2
                        && m.getParameterTypes()[0] == String.class) {
                    set = m;
                    break;
                }
            }
            if (set == null) {
                return "setLongNick 未找到";
            }
            set.setAccessible(true);
            set.invoke(svc, text, cb);
            if (!latch.await(15000, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                return "保存超时";
            }
            if (code[0] == 0) {
                return null;
            }
            return "code=" + code[0] + (err[0].isEmpty() ? "" : " " + err[0]);
        } catch (Throwable t) {
            return "异常 " + chain(t);
        }
    }

        /**
     * 打开宿主原生文本输入界面（与"修改昵称"同一个界面）。
     * smali：LWatchPicElementExtKt;->U2(IVoiceInputService, androidx.fragment.app.Fragment,
     *        String title, int, String pageId, Function2, int, Object)
     */
    public static boolean showHostTextInput(android.app.Activity activity,
                                            Object androidxFragment,
                                            String title, String pageId,
                                            final java.util.function.BiConsumer<Boolean, String> onResult) {
        try {
            final ClassLoader cl = activity.getClassLoader();
            Object runtime = null;
            try {
                Object mobileQQ = Class.forName("mqq.app.MobileQQ", false, cl).getField("sMobileQQ").get(null);
                runtime = mobileQQ.getClass().getMethod("peekAppRuntime").invoke(mobileQQ);
            } catch (Throwable ignored) {}
            if (runtime == null) {
                return false;
            }
            Class<?> visCls = Class.forName("com.tencent.qqnt.watch.ptt.api.IVoiceInputService", false, cl);
            Object voiceSvc = runtime.getClass()
                    .getMethod("getRuntimeService", Class.class, String.class)
                    .invoke(runtime, visCls, "");
            if (voiceSvc == null) {
                return false;
            }
            Class<?> ext = null;
            for (String cn : new String[]{"WatchPicElementExtKt",
                    "com.tencent.qqnt.watch.ui.kit.WatchPicElementExtKt"}) {
                try {
                    ext = Class.forName(cn, false, cl);
                    if (ext != null) break;
                } catch (Throwable ignored) {}
            }
            if (ext == null) {
                com.tencent.qqlitepro.util.Log.w("showHostTextInput: WatchPicElementExtKt 未找到");
                return false;
            }
            Class<?> fragCls = Class.forName("androidx.fragment.app.Fragment", false, cl);
            Class<?> fn2 = Class.forName("kotlin.jvm.functions.Function2", false, cl);
            java.lang.reflect.Method u2 = null;
            for (java.lang.reflect.Method m : ext.getDeclaredMethods()) {
                if (!m.getName().equals("U2")) continue;
                Class<?>[] ps = m.getParameterTypes();
                if (ps.length == 8 && ps[1] == fragCls && ps[5] == fn2) {
                    u2 = m;
                    break;
                }
            }
            if (u2 == null) {
                com.tencent.qqlitepro.util.Log.w("showHostTextInput: U2(8) 未找到");
                return false;
            }
            u2.setAccessible(true);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(fn2.getClassLoader(), new Class<?>[]{fn2},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                            if ("invoke".equals(m.getName()) && args != null && args.length >= 2) {
                                Boolean ok = args[0] instanceof Boolean ? (Boolean) args[0] : Boolean.FALSE;
                                String text = args[1] == null ? "" : String.valueOf(args[1]);
                                try {
                                    onResult.accept(ok, text);
                                } catch (Throwable ignored) {}
                                try {
                                    return Class.forName("kotlin.Unit", false, cl).getField("INSTANCE").get(null);
                                } catch (Throwable ignored) {
                                    return null;
                                }
                            }
                            return null;
                        }
                    });
            u2.invoke(null, voiceSvc, androidxFragment, title, Integer.valueOf(0), pageId, cb,
                    Integer.valueOf(4), null);
            com.tencent.qqlitepro.util.Log.i("已打开宿主文本输入界面 title=" + title);
            return true;
        } catch (Throwable th) {
            com.tencent.qqlitepro.util.Log.w("showHostTextInput 失败: " + th);
            return false;
        }
    }

    /**
     * 取宿主 ClassLoader。
     * 注意：绝不能用 QqKernel.class.getClassLoader() —— 那是模块自己的
     * PathClassLoader，里面没有 mqq.app.MobileQQ 等宿主类，会抛
     * ClassNotFoundException（个性签名"保存失败：异常"的根因）。
     */
    private static java.lang.ClassLoader hostCl() {
        java.lang.ClassLoader cl = sCl;
        if (cl != null) {
            return cl;
        }
        /* 次级来源：当前线程上下文 / 宿主 ActivityThread 的 cls loader */
        try {
            cl = Thread.currentThread().getContextClassLoader();
            if (cl != null && classExists("mqq.app.MobileQQ", cl)) {
                return cl;
            }
        } catch (Throwable ignored) {}
        try {
            Class<?> at = Class.forName("android.app.ActivityThread");
            Object app = at.getMethod("currentApplication").invoke(null);
            if (app != null) {
                cl = app.getClass().getClassLoader();
                if (cl != null) {
                    return cl;
                }
            }
        } catch (Throwable ignored) {}
        return QqKernel.class.getClassLoader();
    }

    private static boolean classExists(String name, java.lang.ClassLoader cl) {
        try {
            Class.forName(name, false, cl);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 用宿主包装层 IProfileService.n(text, cb) 保存签名（与改昵称完全同一条链路） */
    public static String setLongNickViaHostWrapper(String text) {
        /* 优先走内核 ProfileService 直连（不依赖 mqq.app.MobileQQ） */
        String direct = setLongNick(text);
        if (direct == null) {
            return null;
        }
        com.tencent.qqlitepro.util.Log.w("个性签名: 内核直连未成功(" + direct + ")，回退宿主包装层");
        try {
            /* 关键修复：必须用宿主 ClassLoader */
            ClassLoader cl = hostCl();
            Object mobileQQ = Class.forName("mqq.app.MobileQQ", false, cl)
                    .getField("sMobileQQ").get(null);
            Object runtime = mobileQQ.getClass().getMethod("peekAppRuntime").invoke(mobileQQ);
            Class<?> kernelSvcCls = Class.forName(
                    "com.tencent.qqnt.kernel.api.IKernelService", false, cl);
            Object kernelSvc = runtime.getClass().getMethod("getRuntimeService", Class.class, String.class)
                    .invoke(runtime, kernelSvcCls, "");
            Object profile = kernelSvc.getClass().getMethod("getProfileService").invoke(kernelSvc);
            if (profile == null) {
                return "IProfileService 不可用";
            }
            java.lang.reflect.Method n = findMethod(profile.getClass(), "n", String.class, cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
            if (n == null) {
                for (java.lang.reflect.Method m : profile.getClass().getDeclaredMethods()) {
                    if (m.getParameterTypes().length == 2
                            && m.getParameterTypes()[0] == String.class
                            && m.getParameterTypes()[1].isInterface()) {
                        n = m;
                        break;
                    }
                }
            }
            if (n == null) {
                return "IProfileService 保存方法未找到";
            }
            n.setAccessible(true);
            Class<?> cbIface = n.getParameterTypes()[1];
            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            Object cb = java.lang.reflect.Proxy.newProxyInstance(cbIface.getClassLoader(), new Class<?>[]{cbIface},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, java.lang.reflect.Method m, Object[] args) {
                            latch.countDown();
                            Class<?> rt = m.getReturnType();
                            return rt == Boolean.TYPE ? Boolean.FALSE : null;
                        }
                    });
            n.invoke(profile, text, cb);
            latch.await(12, java.util.concurrent.TimeUnit.SECONDS);
            return null;
        } catch (Throwable th) {
            /* 不要把原始堆栈抛给用户，只记日志并给可读提示 */
            com.tencent.qqlitepro.util.Log.w("个性签名保存失败: " + th);
            return friendlyError(th);
        }
    }


    /** 把技术异常翻译成用户能看懂的短提示 */
    private static String friendlyError(Throwable th) {
        try {
            String cn = th == null ? "" : th.getClass().getSimpleName();
            String msg = th == null || th.getMessage() == null ? "" : th.getMessage();
            if (msg.contains("ClassNotFound") || cn.contains("ClassNotFound")) {
                return "宿主组件未就绪，请重启 QQ 后重试";
            }
            if (msg.contains("NoSuchMethod") || cn.contains("NoSuchMethod")) {
                return "当前 QQ 版本不支持该操作";
            }
            if (msg.contains("NullPointer") || cn.contains("NullPointer")) {
                return "宿主服务暂不可用，请稍后重试";
            }
            if (msg.contains("timeout") || msg.contains("Timeout")) {
                return "保存超时，请检查网络后重试";
            }
            if (msg.contains("Permission") || cn.contains("Security")) {
                return "权限不足，无法修改签名";
            }
            return "保存失败，请稍后重试";
        } catch (Throwable ignored) {
            return "保存失败，请稍后重试";
        }
    }

    /** 读当前签名（ProfileService 拉自己的资料，尽力而为） */
    public static String currentLongNick() {
        try {
            Object svc = profileService();
            if (svc == null) {
                return "";
            }
            /* 遍历无参或自参方法找 getSelfProfile 系列调用（尽力读取 longNick）。 */
            for (java.lang.reflect.Method m : svc.getClass().getDeclaredMethods()) {
                String n = m.getName();
                if (!n.startsWith("getSelfProfile")) continue;
                try {
                    m.setAccessible(true);
                    Class<?>[] ps = m.getParameterTypes();
                    Object[] argv = new Object[ps.length];
                    boolean ok = true;
                    for (int i = 0; i < ps.length; i++) {
                        Class<?> pt = ps[i];
                        if (pt == String.class) argv[i] = selfUid();
                        else if (pt == Long.TYPE) argv[i] = Long.valueOf(selfUin());
                        else if (pt.isInterface() || !pt.isPrimitive()) argv[i] = null;
                        else if (pt == Integer.TYPE) argv[i] = Integer.valueOf(0);
                        else if (pt == Boolean.TYPE) argv[i] = Boolean.FALSE;
                        else { ok = false; break; }
                    }
                    if (!ok) continue;
                    Object r = m.invoke(svc, argv);
                    if (r != null) {
                        try {
                            Object v = de.robv.android.xposed.XposedHelpers.getObjectField(r, "longNick");
                            if (v instanceof String) {
                                return (String) v;
                            }
                        } catch (Throwable ignored) {}
                    }
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /** 内核 session：KernelServiceUtil.g()（f().getWrapperSession()） */
    private static Object kernelSessionInstance() {
        /*
         * 抢跑守卫：见 hostAppReady() 的注释。
         * 这里刻意返回 null 而不是抛异常 —— 本方法是"尽力而为"的探测，
         * 调用方都已按 null 处理。
         */
        if (!hostAppReady()) {
            return null;
        }
        try {
            java.lang.reflect.Method g = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            if (g != null) {
                Object v = g.invoke(null, new Object[0]);
                if (v != null) {
                    return v;
                }
            }
            Class<?> utilCls = cls("com.tencent.qqnt.msg.KernelServiceUtil");
            if (utilCls != null) {
                for (java.lang.reflect.Method m2 : utilCls.getDeclaredMethods()) {
                    if (!java.lang.reflect.Modifier.isStatic(m2.getModifiers())) continue;
                    if (m2.getParameterTypes().length != 0) continue;
                    if (!m2.getReturnType().getName().endsWith("IQQNTWrapperSession")) continue;
                    m2.setAccessible(true);
                    Object v2 = m2.invoke(null, new Object[0]);
                    if (v2 != null) {
                        return v2;
                    }
                }
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /**
     * IKernelProfileService：走 session.getProfileService()。
     * 逆向确认：IQQNTWrapperSession.getProfileService() -> IKernelProfileService
     * （含 setLongNick）；而 KernelServiceUtil.d() 返回的是宿主包装层 IProfileService，无 setLongNick。
     */
    private static Object profileService() {
        try {
            Object session = kernelSessionInstance();
            if (session != null) {
                java.lang.reflect.Method m = session.getClass().getMethod("getProfileService");
                m.setAccessible(true);
                Object v = m.invoke(session);
                if (v != null) {
                    return v;
                }
            }
        } catch (Throwable ignored) {}
        /* 兜底：KernelServiceUtil.d()（包装层，可能无 setLongNick） */
        try {
            java.lang.reflect.Method d = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "d", new java.lang.Class[0]);
            if (d != null) {
                return d.invoke(null, new Object[0]);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    /** 对外暴露自身 uid（u_xxx） */
    public static java.lang.String selfUidPublic() {
        try {
            String[] arr = selfUidUin();
            if (arr != null && arr[0] != null) {
                return arr[0];
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /** 自身 uid（u_xxx）；取不到时退回 uin */
    private static String selfUidOrUin() {
        try {
            String[] arr = selfUidUin();
            if (arr != null) {
                if (arr[0] != null && !arr[0].isEmpty()) {
                    return arr[0];
                }
                if (arr[1] != null && !arr[1].isEmpty()) {
                    return arr[1];
                }
            }
        } catch (Throwable ignored) {}
        return "";
    }

    /** 在 profile 对象里逐层找昵称（coreInfo.nick / nick / nickName ...） */
    private static Object digNick(Object root) {
        if (root == null) {
            return null;
        }
        try {
            for (String f : new String[]{"nick", "nickName", "remark", "name"}) {
                Object v = fieldValue(root, f);
                if (v != null && !String.valueOf(v).trim().isEmpty()) {
                    return v;
                }
            }
            /* 常见容器：coreInfo / coreInfoBuddy / simpleInfo */
            for (String f : new String[]{"coreInfo", "coreInfoBuddy", "simpleInfo",
                    "profile", "baseInfo"}) {
                Object v = fieldValue(root, f);
                if (v == null || v == root) {
                    continue;
                }
                Object n = digNick(v);
                if (n != null) {
                    return n;
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 今天 0 点向前推 offsetDays 天的 0 点（毫秒） */
    /**
     * 统计起始时间：N 天前那天的 00:00:00.000。
     *
     * @param offsetDays N（1=昨天0点，7=7天前0点）
     */
    private static long beginOfDayOffset(int offsetDays) {
        java.util.Calendar c = java.util.Calendar.getInstance();
        c.set(java.util.Calendar.HOUR_OF_DAY, 0);
        c.set(java.util.Calendar.MINUTE, 0);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        c.add(java.util.Calendar.DAY_OF_YEAR, -Math.max(1, offsetDays));
        return c.getTimeInMillis();
    }

    /**
     * 按用户需求计算统计区间 [startMs, endMs]。
     *
     * 规则（用户指定）：
     *   - 起点 = 点击时刻的**前一天** 00:00:00
     *   - 终点 = 起点 + N 天 的 00:00:00
     *   即「已经完整过去的 N 个自然日」，不含点击当天。
     *
     * 例：2026-12-12 14:34:35 点击、N=1
     *   → 2026-12-10 00:00:00 ~ 2026-12-11 00:00:00
     *
     * @return long[2]{startMs, endMs}
     */
    public static long[] statsTimeRange(int days) {
        int n = Math.max(1, Math.min(7, days));
        /*
         * ===== 统计区间（最终版）=====
         *
         * 规则：
         *   起点 = 昨天再往前推 **(N-1)** 天 的 00:00:00
         *   终点 = 昨天 23:59:59
         *
         * 这样 N=1 就只覆盖 1 个自然日（昨天），
         * N=7 覆盖最近 7 个完整自然日。
         *
         * 例：2026-12-12 14:34:35 点击
         *   N=1 → 2026-12-11 00:00:00 ~ 2026-12-11 23:59:59
         *   N=2 → 2026-12-10 00:00:00 ~ 2026-12-11 23:59:59
         *   N=7 → 2026-12-05 00:00:00 ~ 2026-12-11 23:59:59
         */
        java.util.Calendar c = java.util.Calendar.getInstance();
        /* 归零到今天的 00:00:00 */
        c.set(java.util.Calendar.HOUR_OF_DAY, 0);
        c.set(java.util.Calendar.MINUTE, 0);
        c.set(java.util.Calendar.SECOND, 0);
        c.set(java.util.Calendar.MILLISECOND, 0);
        /* 退到昨天 00:00:00 */
        c.add(java.util.Calendar.DAY_OF_YEAR, -1);
        /* 终点 = 昨天 23:59:59 */
        java.util.Calendar endCal = (java.util.Calendar) c.clone();
        endCal.set(java.util.Calendar.HOUR_OF_DAY, 23);
        endCal.set(java.util.Calendar.MINUTE, 59);
        endCal.set(java.util.Calendar.SECOND, 59);
        endCal.set(java.util.Calendar.MILLISECOND, 999);
        long end = endCal.getTimeInMillis();
        /* 起点 = 昨天再往前推 (N-1) 天 */
        c.add(java.util.Calendar.DAY_OF_YEAR, -(n - 1));
        long start = c.getTimeInMillis();
        return new long[]{start, end};
    }

    /** 把毫秒格式化成「2026-11-28 15:30:42」 */
    public static String formatStatsTime(long ms) {
        try {
            java.text.SimpleDateFormat f = new java.text.SimpleDateFormat(
                    "yyyy-MM-dd HH:mm:ss", java.util.Locale.US);
            return f.format(new java.util.Date(ms));
        } catch (Throwable ignored) {
            return String.valueOf(ms);
        }
    }

    /** uid -> uin 本地缓存（统计消息时顺带填充，供排行榜头像/QQ号使用） */
    private static final java.util.concurrent.ConcurrentHashMap<String, Long> sUidUinCache =
            new java.util.concurrent.ConcurrentHashMap<>();

    /** uid->uin 缓存上限，防止超大群统计后常驻内存 */
    private static final int UID_UIN_CACHE_MAX = 5000;

    public static void cacheUidUin(String uid, long uin) {
        try {
            if (uid != null && !uid.isEmpty() && uin > 10000L) {
                if (sUidUinCache.size() >= UID_UIN_CACHE_MAX) {
                    /* 满了直接清空：这是纯优化缓存，丢了下轮会重新填 */
                    sUidUinCache.clear();
                }
                sUidUinCache.put(uid.trim(), Long.valueOf(uin));
            }
        } catch (Throwable ignored) {}
    }

    public static Long cachedUinOf(String uid) {
        if (uid == null || uid.isEmpty()) {
            return null;
        }
        return sUidUinCache.get(uid.trim());
    }

    /** 群消息统计结果 */
    public static class GroupMsgStats {
        /** true = 用户手动停止（结果不完整） */
        public boolean stopped = false;
        public int days;
        public long total;
        public java.util.ArrayList<String[]> rank = new java.util.ArrayList<String[]>();
        public String error;
        /** 已拉取的消息条数（用于进度显示） */
        public int fetched;
        /** 预计总条数（粗略估算） */
        public int estimatedTotal;
        /** 耗时毫秒 */
        public long costMs;
        /** 覆盖到的消息类型数量 */
        public int msgTypeCount;
        /** 统计区间起点（毫秒），用于展示「时间段」 */
        public long startMs;
        /** 统计区间终点（毫秒） */
        public long endMs;
    }

    /** 当前统计任务的实时计数（供 UI 每秒轮询） */
    public static volatile int sStatsFetched = 0;
    public static volatile int sStatsHits = 0;
    /** 用户点了「停止统计」 */
    public static volatile boolean sStatsStopRequested = false;

    /** 请求停止当前统计（UI 按钮调用） */
    public static void stopGroupMsgStats() {
        sStatsStopRequested = true;
        com.tencent.qqlitepro.util.Log.i("消息统计: 收到停止请求");
    }
    public static volatile int sStatsEstimated = 0;
    public static volatile long sStatsStartAt = 0L;
    /** 统计完成时间（0=进行中） */
    public static volatile long sStatsDoneAt = 0L;
    /** 统计时间下界（毫秒） */
    public static volatile long sStatsCutoffMs = 0L;
    /** 已扫描到的最老消息时间（毫秒） */
    public static volatile long sStatsOldestMs = 0L;
    /** 最新一条消息时间（毫秒） */
    public static volatile long sStatsNewestMs = 0L;
    public static volatile boolean sStatsRunning = false;

    /** 统计进度回调 */
    public interface StatsProgress {
        /** @param fetched 已读取条数  @param hits 已命中（范围内）条数  @param estimated 估算总量  @param elapsedMs 已用时间 */
        void onProgress(int fetched, int hits, int estimated, long elapsedMs);
    }

    public static int tempChatCount() {
        return sTempChatKnown.size();
    }

    /** 临时会话未读总数（供汇总卡片角标） */
    public static int tempChatTotalUnread() {
        int sum = 0;
        for (java.lang.Integer v : sTempChatUnread.values()) {
            if (v != null && v.intValue() > 0) {
                sum += v.intValue();
            }
        }
        return sum;
    }

    /** 全部临时会话快照：{peerUid, 昵称, 预览, 未读, msgTime} */
    /**
     * 为"全屏临时会话页"构造一个可直接交给宿主渲染的 RecentContactInfo。
     * 会尽量补齐头像/昵称/预览/时间/未读，使宿主卡片能完整显示。
     */
    public static java.lang.Object buildTempChatEntryForUi(java.lang.String peerUid) {
        if (peerUid == null || peerUid.isEmpty()) {
            return null;
        }
        try {
            /*
             * 模板可能尚未捕获（全屏页在列表渲染前打开时）。
             * 这里兜底：直接用内核类 new 一个空条目，
             * 后续 buildTempChatInfo 会逐字段填充，不依赖模板。
             */
            java.lang.Object template = sTempChatTemplate;
            if (template == null) {
                try {
                    template = cls("com.tencent.qqnt.kernel.nativeinterface.RecentContactInfo").newInstance();
                } catch (java.lang.Throwable ignored) {
                }
            }
            java.lang.Object[] v = sTempChatKnown.get(peerUid);
            long uin = v != null ? longOf(v[0]) : 0L;
            java.lang.String nick = v != null ? strOf(v[1]) : "";
            long msgTime = v != null ? longOf(v[2]) : 0L;
            java.lang.Object built = buildTempChatInfo(template, peerUid, uin, 1, nick, msgTime);
            if (built == null) {
                return null;
            }
            /*
             * buildTempChatInfo 现在**只返回 RecentContactChatItem**（不再在失败时
             * 降级返回 RecentContactInfo）。本方法后续是按 RecentContactInfo 的
             * 字段（abstractContent / unreadCnt / unreadChatCnt / unreadFlag）
             * 去写的，所以先把内层的 info 取出来。
             */
            java.lang.Object info = innerContactInfo(built);
            if (info == null) {
                com.tencent.qqlitepro.util.Log.w(
                        "临时会话: buildTempChatEntryForUi 取不到 RecentContactInfo，放弃");
                return null;
            }
            // 预览
            java.lang.String preview = previewOf(v);
            if (preview != null && !preview.isEmpty()) {
                try {
                    de.robv.android.xposed.XposedHelpers.setObjectField(info, "abstractContent", buildAbstractContent(preview));
                } catch (java.lang.Throwable ignored) {
                }
            }
            // 未读（同上：unreadCnt 是 long，unreadChatCnt 是 int，都要写）
            int unread = tempChatUnread(peerUid);
            try {
                de.robv.android.xposed.XposedHelpers.setLongField(info, "unreadCnt", (long) unread);
            } catch (java.lang.Throwable ignored) {
            }
            try {
                de.robv.android.xposed.XposedHelpers.setIntField(info, "unreadChatCnt", unread);
            } catch (java.lang.Throwable ignored) {
            }
            try {
                de.robv.android.xposed.XposedHelpers.setLongField(info, "unreadFlag", unread > 0 ? 1L : 0L);
            } catch (java.lang.Throwable ignored) {
            }
            return info;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 构造界面条目失败 " + chain(th));
            return null;
        }
    }


    /** 临时会话 ChatItem 缓存：同一 uid 必须返回同一对象（RecyclerView 稳定性要求） */
    private static final java.util.concurrent.ConcurrentHashMap<String, java.lang.Object> sTempItemCache =
            new java.util.concurrent.ConcurrentHashMap<String, java.lang.Object>();
    /** 缓存对应的数据指纹（预览/未读/时间变了才重建） */
    private static final java.util.concurrent.ConcurrentHashMap<String, String> sTempItemSig =
            new java.util.concurrent.ConcurrentHashMap<String, String>();

    /** 清空缓存（数据变化后调用） */
    public static void invalidateTempItemCache() {
        sTempItemCache.clear();
        sTempItemSig.clear();
    }

    /** 为指定临时会话构建宿主 RecentContactChatItem（长按菜单需要） */
    public static java.lang.Object tempChatItemFor(java.lang.String peerUid) {
        try {
            if (sTempChatTemplate == null) {
                return null;
            }
            Object[] v = tempChatKnownEntry(peerUid);
            long uin = v != null ? longOf(v[0]) : 0L;
            String nick = v != null ? strOf(v[1]) : peerUid;
            long msgTime = v != null ? longOf(v[2]) : 0L;
            int unread = tempChatUnread(peerUid);
            String preview = previewOf(sTempChatKnown.get(peerUid));
            boolean top = isTempChatTop(peerUid);
            String sig = unread + "|" + msgTime + "|" + preview + "|" + nick + "|" + top;
            /*
             * 不再复用缓存实例（见下方注释：同一 Object 被多次插入会让
             * AsyncListDiffer 误判它们是同一条 item，导致重复/错位）。
             * 签名一致时仍然重建，只是省掉了"要不要重建"的判断成本。
             */
            Object cached = sTempItemCache.get(peerUid);
            if (cached != null && sig.equals(sTempItemSig.get(peerUid))) {
                /* 命中缓存：仍需新建实例，但可跳过部分字段计算 */
            }
            Object built = buildTempChatInfo(sTempChatTemplate, peerUid, uin, 1, nick, msgTime);
            if (built != null) {
                /*
                 * 不要缓存「同一个实例」。
                 *
                 * 原因：这个 item 会被放进宿主 currentList，
                 * 如果多个位置/多轮提交拿到的是同一个 Object，
                 * AsyncListDiffer 的 areItemsTheSame 会对它们全部返回 true，
                 * 宿主会把这些位置当成同一条在移动 → 卡片重复、绑定错位。
                 *
                 * 缓存只保留「签名」用于判断是否需要重建，实例本身每次新建。
                 */
                sTempItemSig.put(peerUid, sig);
            }
            return built;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("tempChatItemFor 失败: " + t);
            return null;
        }
    }

    /**
     * 克隆一个 RecentContactInfo（新实例 + 字段复制），并把未读清零。
     *
     * 用途：当临时会话卡拿不到模板时，作为 getItem 的占位返回值。
     * **绝不能直接返回宿主真实 item** —— 那会共享未读状态，
     * 导致"进入会话后未读数仍显示"以及卡片重复。
     */
    public static java.lang.Object cloneRecentContactInfo(java.lang.Object src) {
        try {
            if (src == null) {
                return null;
            }
            java.lang.Object dst = cls("com.tencent.qqnt.kernel.nativeinterface.RecentContactInfo")
                    .newInstance();
            copyFields(src, dst);
            /* 未读清零，避免把真实会话的未读数带到临时卡上 */
            for (String f : new String[]{"unreadCnt", "unreadFlag", "unreadNum"}) {
                try {
                    de.robv.android.xposed.XposedHelpers.setIntField(dst, f, 0);
                } catch (Throwable ignored) {
                }
            }
            return dst;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 快照已实时读取 sTempChatKnown，这里保留入口以便未来加缓存 */
    public static void ensureTempChatSnapshotFresh() {
        /* no-op：tempChatSnapshot() 每次实时构建 */
    }

    /** 好友 uid 缓存（避免每条临时会话都去调内核） */
    private static final java.util.Set<java.lang.String> sFriendUidCache =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
    /** 好友 uin 集合（加好友后 peerUid 可能从 u_xxx 变数字，需要双维度比对） */
    private static final java.util.Set<java.lang.String> sFriendUinCache =
            java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<>());
    private static volatile long sFriendCacheAt = 0L;
    /*
     * 加好友后要尽快让重复卡片消失：
     * 缓存缩短到 5 秒，并且好友变更（onBuddyListChange）时会主动失效。
     */
    private static final long FRIEND_CACHE_TTL_MS = 5_000L;
    /** 判断结果缓存（uid -> 是否好友），TTL 同好友列表 */
    private static final java.util.Map<java.lang.String, Boolean> sFriendCheckCache =
            new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * 该临时会话是否已经变成好友。
     *
     * 加好友后：宿主会渲染正常好友会话卡，
     * 而 sTempChatKnown 里还留着旧的临时卡记录 → 出现两张一样的卡。
     * 这里用宿主的 isFriend 判断，命中就跳过临时卡。
     */
    private static boolean isTempChatNowFriend(java.lang.String uid) {
        try {
            if (uid == null || uid.isEmpty()) {
                return false;
            }
            long now = System.currentTimeMillis();
            if (now - sFriendCacheAt > FRIEND_CACHE_TTL_MS) {
                refreshFriendUidCache();
                sFriendCacheAt = now;
                sFriendCheckCache.clear();
            }
            Boolean cached = sFriendCheckCache.get(uid);
            if (cached != null) {
                return cached.booleanValue();
            }
            /*
             * 只用好友列表集合判断，**不要调宿主的 isFriend()**：
             * 模块自己 hook 了 isFriend 给临时会话"放行"（永远返回 true），
             * 在模块内部调用它会拿到被篡改的结果，导致所有临时会话都被误判成好友。
             */
            boolean friend = sFriendUidCache.contains(uid);
            /* peerUid 若已变为纯数字（加好友后），用 uin 集合再判一次 */
            if (!friend && uid.matches("\\d{5,12}")) {
                friend = sFriendUinCache.contains(uid);
            }
            sFriendCheckCache.put(uid, Boolean.valueOf(friend));
            return friend;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 主动失效好友缓存（加好友/删好友时调用，让重复卡片立即消失） */
    public static void invalidateFriendCache() {
        try {
            sFriendCacheAt = 0L;
            sFriendCheckCache.clear();
        } catch (Throwable ignored) {
        }
    }

    /** 刷新好友 uid 集合 */
    private static void refreshFriendUidCache() {
        try {
            java.util.Set<java.lang.String> tmp =
                    java.util.Collections.newSetFromMap(
                            new java.util.concurrent.ConcurrentHashMap<java.lang.String, Boolean>());
            java.util.Set<java.lang.String> tmpUin =
                    java.util.Collections.newSetFromMap(
                            new java.util.concurrent.ConcurrentHashMap<java.lang.String, Boolean>());
            java.util.ArrayList<java.lang.Object> buddies = getBuddies();
            if (buddies != null) {
                for (java.lang.Object b : buddies) {
                    if (b == null) continue;
                    /*
                     * extractBuddies 里好友被存成 Map，
                     * 键是 "peerUid"，**不是**对象字段 —— 必须按 Map 读，
                     * 否则永远取不到 uid，过滤就完全失效（加好友后仍重复）。
                     */
                    if (b instanceof java.util.Map) {
                        java.util.Map m = (java.util.Map) b;
                        Object uid = m.get("peerUid");
                        if (uid == null) {
                            uid = m.get("uid");
                        }
                        if (uid != null) {
                            String s2 = String.valueOf(uid).trim();
                            if (!s2.isEmpty()) {
                                tmp.add(s2);
                            }
                        }
                        /* 同时收集 uin（peerUid 可能已变成数字） */
                        Object puin = m.get("peerUin");
                        if (puin != null) {
                            String u = String.valueOf(puin).trim();
                            if (!u.isEmpty() && !"0".equals(u)) {
                                tmpUin.add(u);
                                tmp.add(u);
                            }
                        }
                        continue;
                    }
                    /* 兼容对象形式 */
                    Object uid = fieldValue(b, "uid");
                    if (uid == null) {
                        uid = fieldValue(b, "peerUid");
                    }
                    if (uid != null) {
                        String s2 = String.valueOf(uid).trim();
                        if (!s2.isEmpty()) {
                            tmp.add(s2);
                        }
                    }
                }
            }
            sFriendUidCache.retainAll(tmp);
            sFriendUidCache.addAll(tmp);
            sFriendUinCache.retainAll(tmpUin);
            sFriendUinCache.addAll(tmpUin);
            com.tencent.qqlitepro.util.Log.i("好友缓存: uid=" + sFriendUidCache.size()
                    + " uin=" + sFriendUinCache.size());
        } catch (Throwable ignored) {
        }
    }

    /*
     * 快照缓存（滑动性能关键）：
     * getItem / onBind 在滑动时每帧都会调 tempChatSnapshot()，
     * 每次都要重建 List + 排序 + 逐条查好友，20 条就是 20 次判断，
     * 滑动必然掉帧。这里按「数据版本号」缓存，数据不变直接复用。
     */
    private static volatile java.util.List<java.lang.Object[]> sSnapCache = null;
    private static volatile long sSnapRev = -1L;

    /** 临时会话数据变更时调用，让快照缓存失效 */
    public static synchronized void bumpSnapshot() {
        sSnapRev++;
        sSnapCache = null;
        try {
            com.tencent.qqlitepro.hook.ChatCardInjector.invalidatePlanCache();
        } catch (Throwable ignored) {
        }
    }

    public static java.util.List<java.lang.Object[]> tempChatSnapshot() {
        java.util.List<java.lang.Object[]> cached = sSnapCache;
        if (cached != null && sSnapRev == sDataRev) {
            return cached;
        }
        java.util.List<java.lang.Object[]> fresh = buildTempChatSnapshot();
        sSnapCache = fresh;
        sSnapRev = sDataRev;
        return fresh;
    }

    /** 数据版本号：任何写 sTempChatKnown 的地方都应 +1 */
    private static volatile long sDataRev = 0L;

    private static java.util.List<java.lang.Object[]> buildTempChatSnapshot() {
        java.util.ArrayList<java.lang.Object[]> out = new java.util.ArrayList<>();
        try {
            /* 关键：每次取快照前确认账号未切换，否则会渲染上一个账号的卡片 */
            ensureTempChatOwner();
            java.util.ArrayList<java.util.Map.Entry> list =
                    new java.util.ArrayList<>(sTempChatKnown.entrySet());
            /*
             * ===== 按「会话时间」倒序排序（需求：卡片顺序随消息时间变化）=====
             *
             * sTempChatKnown 是 ConcurrentHashMap，entrySet() 的迭代顺序
             * **不保证**与插入/时间有关（哈希桶顺序）。
             * 之前不做任何排序，于是临时会话列表的顺序完全随机，
             * 来了新消息也不会往上走 —— 用户反馈的「卡片顺序不随消息时间变」。
             *
             * 现在按 value[2]（msgTime，毫秒）倒序：
             *   最新的消息 → 排最前。
             * 时间相同的用 uid 做稳定兜底，避免每次刷新顺序抖动。
             */
            try {
                java.util.Collections.sort(list, new java.util.Comparator<java.util.Map.Entry>() {
                    @Override
                    public int compare(java.util.Map.Entry a, java.util.Map.Entry b) {
                        long ta = 0L;
                        long tb = 0L;
                        try {
                            java.lang.Object[] va = (java.lang.Object[]) a.getValue();
                            java.lang.Object[] vb = (java.lang.Object[]) b.getValue();
                            if (va != null && va.length > 2) ta = longOf(va[2]);
                            if (vb != null && vb.length > 2) tb = longOf(vb[2]);
                        } catch (Throwable ignored) {
                        }
                        if (ta != tb) {
                            return ta > tb ? -1 : 1;   /* 时间新的在前 */
                        }
                        String ka = String.valueOf(a.getKey());
                        String kb = String.valueOf(b.getKey());
                        return ka.compareTo(kb);
                    }
                });
            } catch (Throwable ignored) {
            }
            /*
             * 去重 + 好友过滤：
             *  1) 同一 uid 只保留最新一条（防重复卡）
             *  2) 该 uid 已经是好友 → 不再作为"临时会话"展示。
             *     加好友后宿主会自己渲染一张正常好友会话卡，
             *     如果这里还保留临时卡，就会出现两张一模一样的卡片。
             */
            java.util.HashSet<java.lang.String> seenUid = new java.util.HashSet<>();
            /*
             * 第二层去重：同一个人可能存在两条记录 ——
             * 一条 uid 是 u_xxx，另一条 uid 是数字 uin（不同来源登记），
             * 按 uid 去重挡不住，会渲染成两张一模一样的卡。
             * 这里再用 uin / (昵称+预览) 做归并。
             */
            java.util.HashSet<java.lang.String> seenIdentity = new java.util.HashSet<>();
            int skippedFriend = 0;
            int skippedDup = 0;
            for (java.util.Map.Entry e : list) {
                java.lang.String uid = (java.lang.String) e.getKey();
                java.lang.Object[] v = (java.lang.Object[]) e.getValue();
                if (uid == null || uid.isEmpty() || v == null) {
                    continue;
                }
                java.lang.String norm = uid.trim();
                if (!seenUid.add(norm)) {
                    continue;
                }
                if (isTempChatNowFriend(norm)) {
                    skippedFriend++;
                    continue;
                }
                /* 身份键：uin 优先（唯一），没有则用 昵称|预览 兜底 */
                long uin = longOf(v[0]);
                String nick = strOf(v[1]);
                String prev = previewOf(v);
                java.lang.String ident = uin > 0
                        ? ("uin:" + uin)
                        : ("nn:" + nick + "|" + (prev == null ? "" : prev));
                if (!seenIdentity.add(ident)) {
                    skippedDup++;
                    continue;
                }
                if (sSnapshotDbg++ < 5) {
                    com.tencent.qqlitepro.util.Log.i("[临时会话快照] uid=" + norm
                            + " uin=" + uin + " nick=" + nick
                            + " chatType=" + intOf(v[4]) + " order=" + intOf(v[3])
                            + " prev=" + prev);
                }
                out.add(new java.lang.Object[]{norm, nick, prev,
                        java.lang.Integer.valueOf(tempChatUnread(norm)),
                        java.lang.Long.valueOf(longOf(v[2])),
                        /*
                         * [6] = uin
                         *
                         * 宿主 AIO 页用 uin 去 ContactRepo / 头像服务查资料。
                         * 不传的话标题会显示成 u_xxx、头像是默认灰头像
                         * （「聊天界面不显示头像、真实昵称」的根因）。
                         * v[0] 就是登记时存下的 uin。
                         */
                        java.lang.Long.valueOf(uin),
                        /*
                         * [5] = chatType
                         *
                         * 之前没带这个字段，导致 TempChatPage 点卡片时只能传 0，
                         * 而宿主 navigateToAIOActivity 需要正确的 chatType
                         * 才能定位会话 —— 实测日志是
                         *   "uid is u_xxx, chatType is 0, uin is 0"
                         * 于是跳转失败，表现为「点了不进入」。
                         */
                        /*
                         * [5] = chatType
                         *
                         * sTempChatKnown 的 value 结构（见 rememberTempChat /
                         * 反序列化处）是：
                         *     [0] uin       [1] nick     [2] time
                         *     [3] order     [4] chatType [5] preview
                         *
                         * 上一版错取了 v[3]（order），于是 TempChatPage
                         * 拿到的是排序值 100 这种数字，跳转日志变成
                         *     "[会话跳转] ... chatType=100"
                         * 宿主按 chatType=100 找不到会话 → 点卡片进不去。
                         *
                         * 正确字段是 v[4]。
                         */
                        java.lang.Integer.valueOf(intOf(v[4]))});
            }
            if (skippedDup > 0) {
                com.tencent.qqlitepro.util.Log.i(
                        "临时会话: 已按 uin/昵称归并 " + skippedDup + " 条重复记录");
            }
            if (skippedFriend > 0) {
                com.tencent.qqlitepro.util.Log.i(
                        "临时会话: 已跳过 " + skippedFriend + " 条（已成为好友，由宿主正常卡片展示）");
            }
            out.sort(new java.util.Comparator<java.lang.Object[]>() {
                @Override
                public int compare(java.lang.Object[] a, java.lang.Object[] b) {
                    boolean topA = isTempChatTop((java.lang.String) a[0]);
                    boolean topB = isTempChatTop((java.lang.String) b[0]);
                    if (topA != topB) {
                        return topA ? -1 : 1;
                    }
                    long ta = ((java.lang.Long) a[4]).longValue();
                    long tb = ((java.lang.Long) b[4]).longValue();
                    if (ta != tb) {
                        return java.lang.Long.compare(tb, ta);
                    }
                    return ((java.lang.String) a[0]).compareTo((java.lang.String) b[0]);
                }
            });
        } catch (java.lang.Throwable ignored) {
        }
        return out;
    }


    private static java.lang.String strictKey(java.lang.String peerUid) {
        return peerUid == null ? "" : peerUid.trim();
    }

    /** 临时会话是否置顶 */
    /** 清空某个临时会话的预览（清空消息菜单用） */
    public static void clearTempChatPreview(java.lang.String peerUid) {
        if (peerUid == null || peerUid.isEmpty()) {
            return;
        }
        java.lang.Object[] v = sTempChatKnown.get(peerUid);
        if (v != null && v.length > 5) {
            v[5] = "";
        }
        refreshTempChatList();
    }

    /** 该 peerUid 是否为登记过的临时会话 */
    public static boolean isTempChat(java.lang.String peerUid) {
        return peerUid != null && !peerUid.isEmpty() && sTempChatKnown.containsKey(peerUid);
    }

    public static boolean isTempChatTop(java.lang.String peerUid) {
        if (peerUid == null || peerUid.isEmpty()) {
            return false;
        }
        return loadTempChatFlags(TEMP_CHAT_TOP_PREF_KEY).contains(strictKey(peerUid));
    }

    /** 设置/取消临时会话置顶（只影响这一个 peerUid） */
    public static void setTempChatTop(java.lang.String peerUid, boolean top) {
        if (peerUid == null || peerUid.isEmpty()) {
            return;
        }
        java.lang.String uid = strictKey(peerUid);
        java.util.Set<java.lang.String> live = tempChatFlags(TEMP_CHAT_TOP_PREF_KEY);
        synchronized (live) {
            if (top) {
                live.add(uid);
            } else {
                live.remove(uid);
            }
        }
        persistTempChatFlag(TEMP_CHAT_TOP_PREF_KEY);
        com.tencent.qqlitepro.util.Log.i("临时会话: 置顶 " + uid + " = " + top
                + "（当前置顶数 " + live.size() + "）");
        refreshTempChatList();
    }

    /** 把内存中的标志集合写回 SharedPreferences */
    private static void persistTempChatFlag(java.lang.String key) {
        try {
            android.content.Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c == null) {
                return;
            }
            java.util.Set<java.lang.String> live = tempChatFlags(key);
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            synchronized (live) {
                for (java.lang.String one : live) {
                    sb.append(one).append('\n');
                }
            }
            c.getSharedPreferences(TEMP_CHAT_PREF, 0).edit().putString(key, sb.toString()).apply();
        } catch (java.lang.Throwable ignored) {
        }
    }

    /** 临时会话是否免打扰 */
    public static boolean isTempChatDnd(java.lang.String peerUid) {
        if (peerUid == null || peerUid.isEmpty()) {
            return false;
        }
        return loadTempChatFlags(TEMP_CHAT_DND_PREF_KEY).contains(strictKey(peerUid));
    }

    /** 设置/取消临时会话免打扰 */
    public static void setTempChatDnd(java.lang.String peerUid, boolean dnd) {
        if (peerUid == null || peerUid.isEmpty()) {
            return;
        }
        java.lang.String uid = strictKey(peerUid);
        java.util.Set<java.lang.String> live = tempChatFlags(TEMP_CHAT_DND_PREF_KEY);
        synchronized (live) {
            if (dnd) {
                live.add(uid);
            } else {
                live.remove(uid);
            }
        }
        persistTempChatFlag(TEMP_CHAT_DND_PREF_KEY);
        com.tencent.qqlitepro.util.Log.i("临时会话: 免打扰 " + uid + " = " + dnd
                + "（当前免打扰数 " + live.size() + "）");
    }

    private static int orderOf(java.lang.Object[] objArr) {
        if (objArr == null || objArr.length <= 4) {
            return -1;
        }
        return intOf(objArr[4]);
    }

    public static java.lang.String previewOf(java.lang.Object[] objArr) {
        return (objArr == null || objArr.length <= 5) ? "" : strOf(objArr[5]);
    }

    private static void setTempChatPreview(java.lang.String str, java.lang.String str2) {
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap;
        java.lang.Object[] objArr;
        if (str == null || str.isEmpty() || str2 == null || str2.isEmpty() || (objArr = (concurrentHashMap = sTempChatKnown).get(str)) == null || str2.equals(previewOf(objArr))) {
            return;
        }
        concurrentHashMap.put(str, new java.lang.Object[]{objArr[0], objArr[1], objArr[2], objArr[3], objArr[4], str2});
        saveTempChatKnown();
        com.tencent.qqlitepro.util.Log.i("临时会话: 更新消息预览 peerUid=" + str + " 预览=" + str2);
    }

    private static void rememberTempChatOrder(java.lang.String str, int i) {
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap;
        java.lang.Object[] objArr;
        if (str == null || i < 0 || (objArr = (concurrentHashMap = sTempChatKnown).get(str)) == null || orderOf(objArr) == i) {
            return;
        }
        java.lang.Object[] objArr2 = new java.lang.Object[6];
        objArr2[0] = objArr[0];
        objArr2[1] = objArr[1];
        objArr2[2] = objArr[2];
        objArr2[3] = objArr[3];
        objArr2[4] = java.lang.Integer.valueOf(i);
        objArr2[5] = objArr.length > 5 ? objArr[5] : "";
        concurrentHashMap.put(str, objArr2);
        saveTempChatKnown();
    }

    /**
     * 公开的临时会话登记入口（供插件补录使用）。
     *
     * 模块自身的收消息 hook 会自动登记，一般无需调用；
     * 插件在需要"手工把某个会话标记为临时会话"时使用。
     */
    public static void registerTempChatPublic(java.lang.String peerUid, long uin, java.lang.String nick) {
        try {
            if (peerUid == null || peerUid.isEmpty()) {
                return;
            }
            registerTempChat(peerUid, uin, 1, nick, System.currentTimeMillis(), null);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("registerTempChatPublic 失败: " + t);
        }
    }

    private static void registerTempChat(java.lang.String str, long j, int i, java.lang.String str2, long j2, java.lang.Object obj) {
        long jLongOf;
        if (obj != null && obj.getClass().getName().contains("PlatformRecentContactsDataSource")) {
            noteTempChatDatasource(obj);
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap = sTempChatPending;
        java.lang.Object[] objArr = concurrentHashMap.get(str);
        java.lang.String strTrim = str2 == null ? "" : str2.trim();
        if (strTrim.isEmpty() && objArr != null) {
            strTrim = strOf(objArr[2]);
        }
        java.lang.String str3 = strTrim;
        if (j != 0) {
            jLongOf = j;
        } else {
            jLongOf = objArr != null ? longOf(objArr[0]) : 0L;
        }
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis();
        long jSecondsToMs = secondsToMs(j2);
        boolean isNew = objArr == null || longOf(objArr[3]) == 0L;
        concurrentHashMap.put(str, new java.lang.Object[]{java.lang.Long.valueOf(jLongOf), java.lang.Integer.valueOf(i), str3, java.lang.Long.valueOf(jCurrentTimeMillis)});
        rememberTempChat(str, jLongOf, str3, jSecondsToMs, i);
        /*
         * 修复"临时会话右侧没有消息数气泡"：
         * 新消息到达（首次登记）时给该 peerUid 累加未读，
         * 与宿主自己发消息的回显区分开：只有 msgTime 推进才算新消息。
         */
        /* 只有"未读过期"的消息才累加：进入过会话并读到最新后，旧消息不再计数 */
        if (isNew && !tempChatSeen(str, jSecondsToMs)) {
            bumpTempChatUnread(str, 1);
        }
        com.tencent.qqlitepro.util.Log.i("临时会话: 登记待显示 peerUid=" + str + " uin=" + jLongOf + " chatType=" + i + " nick=" + str3 + " msgTime=" + jSecondsToMs + " 待显示数=" + concurrentHashMap.size());
        refreshTempChatList();
        if (str3.isEmpty()) {
            new java.lang.Thread(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda29(i, str), "temp-chat-nick").start();
        }
    }

    static /* synthetic */ void lambda$registerTempChat$20(int i, java.lang.String str) {
        /*
         * 抢跑守卫：fetchTempChatNick 走内核，宿主运行时未就绪时
         * 会把 MsfCore 静态初始化拽起来（见 hostAppReady 注释）。
         * 这里只是「补昵称」，拿不到就维持原样，不重试。
         */
        if (!hostAppReady()) {
            return;
        }
        java.lang.String strFetchTempChatNick = fetchTempChatNick(i, str);
        if (strFetchTempChatNick == null || strFetchTempChatNick.isEmpty()) {
            return;
        }
        java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Object[]> concurrentHashMap = sTempChatPending;
        java.lang.Object[] objArr = concurrentHashMap.get(str);
        if (objArr != null) {
            concurrentHashMap.put(str, new java.lang.Object[]{objArr[0], objArr[1], strFetchTempChatNick, objArr[3]});
        }
        rememberTempChat(str, objArr != null ? longOf(objArr[0]) : 0L, strFetchTempChatNick, 0L, i);
        refreshTempChatList();
    }

    public static void refreshTempChatList() {
        new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda15());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean refreshTempChatListOnMain() {
        java.lang.reflect.Method methodFindMethod;
        try {
            java.lang.Object obj = sTempChatDatasource;
            if (obj == null || (methodFindMethod = findMethod(obj.getClass(), "g", new java.lang.Class[0])) == null) {
                return false;
            }
            java.lang.Object objInvoke = methodFindMethod.invoke(obj, new java.lang.Object[0]);
            com.tencent.qqlitepro.util.Log.i("临时会话: 触发会话列表刷新 g()=" + objInvoke);
            /*
             * 修复"临时会话卡片根本不出现 / 恢复流程提前放弃"：
             * 旧逻辑要求 g() 严格返回 Boolean.TRUE 才算成功，
             * 很多 ROM 版本 g() 返回 void 或 false（仅仅表示"无需重算"），
             * 于是恢复线程认为失败，一直重试到超时后放弃，卡片永远不注入。
             * 只要方法调用没抛异常，就说明数据源可用，视为成功。
             */
            return true;
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("临时会话: 触发刷新失败 " + chain(thRethrow6));
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void noteTempChatDatasource(java.lang.Object obj) {
        if (obj == null || obj == sTempChatDatasource) {
            return;
        }
        sTempChatDatasource = obj;
        refreshTempChatList();
    }

    private static void scheduleTempChatRestore() {
        sTempChatRestoreDone = false;
        android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        java.lang.Runnable[] runnableArr = new java.lang.Runnable[1];
        runnableArr[0] = new com.tencent.qqlitepro.http.QqKernel.AnonymousClass15(java.lang.System.currentTimeMillis(), handler, runnableArr);
        handler.post(runnableArr[0]);
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$15, reason: invalid class name */
    static class AnonymousClass15 implements java.lang.Runnable {
        final /* synthetic */ android.os.Handler val$h;
        final /* synthetic */ long val$start;
        final /* synthetic */ java.lang.Runnable[] val$task;

        AnonymousClass15(long j, android.os.Handler handler, java.lang.Runnable[] runnableArr) {
            this.val$start = j;
            this.val$h = handler;
            this.val$task = runnableArr;
        }

        @Override // java.lang.Runnable
        public void run() {
            if (com.tencent.qqlitepro.http.QqKernel.sTempChatRestoreDone) {
                return;
            }
            if (com.tencent.qqlitepro.http.QqKernel.refreshTempChatListOnMain()) {
                com.tencent.qqlitepro.http.QqKernel.sTempChatRestoreDone = true;
                com.tencent.qqlitepro.util.Log.i("临时会话: 数据源就绪，已立即原位注入（用时 " + (java.lang.System.currentTimeMillis() - this.val$start) + "ms）");
                return;
            }
            long jCurrentTimeMillis = java.lang.System.currentTimeMillis() - this.val$start;
            if (jCurrentTimeMillis >= 60000) {
                com.tencent.qqlitepro.util.Log.i("临时会话: 原位注入轮询结束（数据源始终未就绪）");
            } else {
                this.val$h.postDelayed(this.val$task[0], jCurrentTimeMillis < 10000 ? 300L : 1500L);
            }
        }
    }

    /* ===== 临时会话：未读消息数（按 peerUid 独立，右侧气泡依赖它） ===== */
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Integer> sTempChatUnread =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.lang.String TEMP_CHAT_UNREAD_PREF_KEY = "unread_counts";

    /** 已读时间戳：清除未读时记录，之后只有更新的消息才重新计数 */
    private static final java.util.concurrent.ConcurrentHashMap<java.lang.String, java.lang.Long>
            sTempChatReadAt = new java.util.concurrent.ConcurrentHashMap<>();

    /** 记录某临时会话的未读数；count<=0 视为"已读"，记录已读时间 */
    public static void setTempChatUnread(java.lang.String peerUid, int count) {
        if (peerUid == null || peerUid.isEmpty()) {
            return;
        }
        java.lang.String key = strictKey(peerUid);
        if (count <= 0) {
            sTempChatUnread.remove(key);
            sTempChatReadAt.put(key, java.lang.Long.valueOf(java.lang.System.currentTimeMillis()));
        } else {
            sTempChatUnread.put(key, java.lang.Integer.valueOf(count));
        }
        /*
         * 关键：未读数变了，快照/plan 缓存必须失效，
         * 否则读到的还是旧未读（表现为"进入会话返回后小红点/数字还在"）。
         */
        sDataRev++;
        sSnapCache = null;
        try {
            com.tencent.qqlitepro.hook.ChatCardInjector.invalidatePlanCache();
        } catch (Throwable ignored) {
        }
        /* 该临时卡的 item 缓存也要作废（sig 里含 unread） */
        try {
            sTempItemCache.remove(key);
            sTempItemSig.remove(key);
        } catch (Throwable ignored) {
        }
        saveTempChatUnread();
        refreshTempChatList();
    }

    /** 当前会话是否已读到最新（msgTime <= 已读时间则不再计数） */
    public static boolean tempChatSeen(java.lang.String peerUid, long msgTimeMs) {
        if (peerUid == null || peerUid.isEmpty()) {
            return false;
        }
        java.lang.Long at = sTempChatReadAt.get(strictKey(peerUid));
        return at != null && msgTimeMs <= at.longValue() + 2000L;
    }

    /** 清未读日志节流（避免 onResume 高频刷屏） */
    private static volatile long sLastAutoReadLog = 0L;

    /**
     * 通用兜底：判断某个 Activity 当前是否处在某个「临时会话」里，是则清掉未读。
     *
     * 识别策略（从最可靠到最宽松，任一中即算命中）：
     *   1) Activity 的 Intent extras 里的 peerUid / uin / 会话 id
     *   2) Activity 标题栏文本里出现该临时会话的昵称
     *   3) Activity 的 View 树里出现该临时会话的 peerUid 字符串
     *
     * 只做「清除」这一个动作，命中后立刻返回，开销极小。
     */
    public static void markReadIfInTempChat(android.app.Activity activity) {
        if (activity == null) {
            return;
        }
        try {
            if (sTempChatKnown.isEmpty()) {
                return;
            }
            /* 1) Intent extras */
            try {
                android.content.Intent it = activity.getIntent();
                if (it != null) {
                    android.os.Bundle ex = it.getExtras();
                    if (ex != null) {
                        for (String k : ex.keySet()) {
                            Object v = ex.get(k);
                            if (v == null) {
                                continue;
                            }
                            if (!(v instanceof String) && !(v instanceof Number)) {
                                continue;
                            }
                            String cand = String.valueOf(v).trim();
                            if (cand.isEmpty()) {
                                continue;
                            }
                            String hit = matchTempChatUid(cand);
                            if (hit != null) {
                                autoMarkRead(hit, "intent");
                                return;
                            }
                        }
                    }
                    /* data / 组件名里也可能带 */
                    String data = it.getDataString();
                    if (data != null) {
                        String hit = matchTempChatUid(data);
                        if (hit != null) {
                            autoMarkRead(hit, "intent-data");
                            return;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            /* 2) 标题栏文本匹配昵称 */
            try {
                CharSequence title = activity.getTitle();
                String ts = title == null ? "" : title.toString();
                if (!ts.isEmpty()) {
                    for (java.util.Map.Entry<String, Object[]> e : sTempChatKnown.entrySet()) {
                        Object[] v = e.getValue();
                        if (v == null) {
                            continue;
                        }
                        String nick = strOf(v[1]);
                        if (nick == null || nick.trim().isEmpty()) {
                            continue;
                        }
                        nick = nick.replace(TEMP_CHAT_TAG, "").trim();
                        if (!nick.isEmpty() && ts.contains(nick)) {
                            autoMarkRead(e.getKey(), "title");
                            return;
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            /* 3) View 树标签兜底 */
            try {
                android.view.View root = activity.getWindow() == null
                        ? null : activity.getWindow().getDecorView();
                String hit = findTempUidInViewTree(root);
                if (hit != null) {
                    autoMarkRead(hit, "view");
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        }
    }

    /** 在 View 树里找临时会话 uid（深度受限，避免拖慢 onResume） */
    private static String findTempUidInViewTree(android.view.View v) {
        if (v == null) {
            return null;
        }
        try {
            java.util.ArrayDeque<android.view.View> q = new java.util.ArrayDeque<>();
            q.add(v);
            int visited = 0;
            while (!q.isEmpty() && visited < 80) {
                android.view.View cur = q.poll();
                visited++;
                if (cur == null) continue;
                try {
                    Object tag = cur.getTag();
                    if (tag instanceof String) {
                        String hit = matchTempChatUid((String) tag);
                        if (hit != null) return hit;
                    }
                } catch (Throwable ignored) {
                }
                if (cur instanceof android.view.ViewGroup) {
                    android.view.ViewGroup g = (android.view.ViewGroup) cur;
                    int n = g.getChildCount();
                    for (int i = 0; i < n && i < 20; i++) {
                        try {
                            q.add(g.getChildAt(i));
                        } catch (Throwable ignored) {
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static void autoMarkRead(String uid, String from) {
        try {
            if (tempChatUnread(uid) <= 0) {
                return;   /* 本来就没未读，不必折腾 */
            }
            markTempChatRead(uid);
            long now = System.currentTimeMillis();
            if (now - sLastAutoReadLog > 2000L) {
                sLastAutoReadLog = now;
                com.tencent.qqlitepro.util.Log.i(
                        "临时会话: 自动清未读 uid=" + uid + " (via " + from + ")");
            }
        } catch (Throwable ignored) {
        }
    }

    /** 清空某会话未读（进入会话时调用） */
    public static void markTempChatRead(java.lang.String peerUid) {
        setTempChatUnread(peerUid, 0);
    }

    /** 读取某临时会话的未读数 */
    public static int tempChatUnread(java.lang.String peerUid) {
        if (peerUid == null || peerUid.isEmpty()) {
            return 0;
        }
        java.lang.Integer v = sTempChatUnread.get(strictKey(peerUid));
        int local = v == null ? 0 : v.intValue();
        /*
         * 未读修正（需求：显示修复，不计新增）：
         * 以内核 getMsgUnreadCount() 为权威值，
         * 本地表只在内核没有该会话时兜底。
         * 这样「PC 端已读 / 杀进程期间的消息 / 多设备」造成的偏差
         * 会被内核真实值覆盖，不再出现数字挂着不掉或偏少。
         */
        try {
            return com.tencent.qqlitepro.qqmax.UnreadFixer
                    .corrected(peerUid, local);
        } catch (Throwable ignored) {
            return local;
        }
    }

    /**
     * 直接写本地未读表（供 UnreadFixer.syncFromKernel 用）。
     *
     * 与 bumpTempChatUnread 的区别：这个是「覆盖」，不做累加，
     * 因为同步的目标就是把本地值拉齐到内核值。
     */
    public static void setTempChatUnreadRaw(java.lang.String peerUid, int count) {
        if (peerUid == null || peerUid.isEmpty()) {
            return;
        }
        try {
            String key = strictKey(peerUid);
            if (count <= 0) {
                sTempChatUnread.remove(key);
            } else {
                sTempChatUnread.put(key, java.lang.Integer.valueOf(count));
            }
        } catch (Throwable ignored) {
        }
    }

    /** 累加未读（收到新消息时调用） */
    public static void bumpTempChatUnread(java.lang.String peerUid, int delta) {
        if (peerUid == null || peerUid.isEmpty() || delta == 0) {
            return;
        }
        setTempChatUnread(peerUid, java.lang.Math.max(0, tempChatUnread(peerUid) + delta));
    }

    private static void loadTempChatUnread() {
        try {
            android.content.Context c = appContext();
            if (c == null) {
                return;
            }
            java.lang.String raw = c.getSharedPreferences(TEMP_CHAT_PREF, 0).getString(TEMP_CHAT_UNREAD_PREF_KEY, "");
            if (raw == null || raw.isEmpty()) {
                return;
            }
            for (java.lang.String line : raw.split("\n")) {
                int idx = line.indexOf('\t');
                if (idx > 0) {
                    try {
                        int n = java.lang.Integer.parseInt(line.substring(idx + 1).trim());
                        if (n > 0) {
                            sTempChatUnread.put(line.substring(0, idx), java.lang.Integer.valueOf(n));
                        }
                    } catch (java.lang.Throwable ignored) {
                    }
                }
            }
        } catch (java.lang.Throwable ignored) {
        }
    }

    private static void saveTempChatUnread() {
        try {
            android.content.Context c = appContext();
            if (c == null) {
                return;
            }
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            for (java.util.Map.Entry<java.lang.String, java.lang.Integer> e : sTempChatUnread.entrySet()) {
                sb.append(e.getKey()).append('\t').append(e.getValue().intValue()).append('\n');
            }
            c.getSharedPreferences(TEMP_CHAT_PREF, 0).edit()
                    .putString(TEMP_CHAT_UNREAD_PREF_KEY, sb.toString()).apply();
        } catch (java.lang.Throwable ignored) {
        }
    }

    /** 只合成 RecentContactInfo（用于数据源列表，不能返回 ChatItem） */
    private static java.lang.Object buildTempChatInfoRecentInfoOnly(java.lang.Object obj, java.lang.String str,
                                                                    long j, int i, java.lang.String str2, long j2) {
        java.lang.Object wrapped = buildTempChatInfo(obj, str, j, i, str2, j2);
        if (wrapped == null) {
            return null;
        }
        /* buildTempChatInfo 可能返回 ChatItem（含 a 字段 = RecentContactInfo）；这里取回 info */
        try {
            if (!wrapped.getClass().getName().endsWith("RecentContactInfo")) {
                java.lang.Object inner = de.robv.android.xposed.XposedHelpers.getObjectField(wrapped, "a");
                if (inner != null && inner.getClass().getName().endsWith("RecentContactInfo")) {
                    return inner;
                }
            }
        } catch (Throwable ignored) {}
        return wrapped;
    }


    /**
     * 从 ChatItem 里取出内层 RecentContactInfo。
     *
     * 若传入的本身就是 RecentContactInfo（旧路径可能返回），直接原样返回，
     * 保证向后兼容。
     */
    private static java.lang.Object innerContactInfo(java.lang.Object built) {
        if (built == null) {
            return null;
        }
        String cn = built.getClass().getName();
        if (cn.endsWith("RecentContactInfo")) {
            return built;
        }
        try {
            java.lang.Object inner = de.robv.android.xposed.XposedHelpers
                    .getObjectField(built, "a");
            if (inner != null && inner.getClass().getName().endsWith("RecentContactInfo")) {
                return inner;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 用宿主模板克隆出一个可直接放进会话列表的 RecentContactChatItem。
     *
     * ============ 历史问题（本次重写的原因） ============
     *
     * 原实现有 4 条构造路径，彼此完整度差异巨大，且存在致命缺陷：
     *
     *   路径1 Unsafe 常规：设了 a/b/d/f/g/h/i + 若干集合，较完整
     *   路径2 反射构造器：按「k==3?str : k==6?timeTxt : ""」猜参数，
     *                      宿主版本一变就错位；末参传 null 还会破坏 Kotlin 非空校验
     *   路径3 克隆原型  ：proto 被硬编码为 null，**永远跳过**（死代码）
     *   路径4 Unsafe 回退：只设 a/b/d/e，宿主读 f/h/i 时必 NPE
     *
     * 并且**所有路径都从不设置 v（viewType）字段**。
     * 宿主侧的真实调用链是：
     *
     *   ChatsListAdapter.getItemViewType(pos)
     *     → RecentBuilderFactoryProvider.a(style).b(item)
     *     → WatchRecentBuilderFactory.b(item):
     *           if (item instanceof ViewBindingAdapterItem)
     *               return item.d();          // d() 读的就是字段 v
     *           else
     *               return RecentBuilderConstantKt.b[0];
     *
     * 而 style 只注册了 "0"(WatchRecentBuilderFactory) 与 "-1"(BlankBuilderFactory)，
     * 未知样式会落到 BlankBuilderFactory.b() 抛 NotImplementedError 直接闪退
     * （实测已发生 3 次，堆栈为 BlankBuilderFactory.b / ChatsListAdapter.getItemViewType）。
     *
     * ============ 本实现 ============
     *
     * 只保留**一条**构造路径（Unsafe.allocateInstance + 逐字段填充），
     * 因为它是唯一能绕过 Kotlin 非空构造器校验、又能保证字段完整的方式：
     *
     *   1. 用 Unsafe 分配实例（不执行构造器）
     *   2. 把宿主模板 RecentContactInfo 的字段拷进新对象
     *   3. 覆盖 peerUid / peerUin / contactId / peerName / chatType / 时间 / 未读
     *   4. 构造全部非空子对象：RecentContactInfo、TitleInfo、SummaryInfo、
     *      UnreadInfo、AvatarInfo、VasInfo
     *   5. 初始化所有集合/容器字段（n/o/u/y/z/A/B）避免 hashCode/equals NPE
     *   6. **设置 v（viewType）**，并保证其等于宿主当前 style 期望的值
     *   7. 自检：所有关键字段非 null 才返回，否则打日志 + 返回 null
     *      —— 宁可列表里没有这张卡，也不能让宿主闪退
     *
     * 返回 null 时调用方（buildMailCardItem / 临时会话注入）必须跳过本次注入。
     */
    private static java.lang.Object buildTempChatInfo(java.lang.Object obj, java.lang.String str, long j, int i, java.lang.String str2, long j2) {
        final String TAG = "临时会话";
        try {
            Class<?> infoCls = cls("com.tencent.qqnt.kernel.nativeinterface.RecentContactInfo");
            Class<?> itemCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem");
            Class<?> titleCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem$TitleInfo");
            Class<?> sumCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem$SummaryInfo");
            Class<?> unreadCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem$UnreadInfo");
            Class<?> avatarCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem$AvatarInfo");
            Class<?> vasCls = cls("com.tencent.qqnt.chats.core.adapter.itemdata.RecentContactChatItem$VasInfo");
            if (infoCls == null || itemCls == null || titleCls == null || sumCls == null) {
                com.tencent.qqlitepro.util.Log.w(TAG + ": 宿主类缺失，无法构造（info=" + infoCls
                        + " item=" + itemCls + "）");
                return null;
            }

            /* ---------- 1. 构造 RecentContactInfo ---------- */
            Object info = infoCls.newInstance();
            copyFields(obj, info);          // 继承模板字段

            long uin = j != 0 ? j : digitsOf(str);
            long contactId = uin != 0
                    ? uin
                    : ((long) java.lang.Math.abs(str.hashCode() & Integer.MAX_VALUE)) + 900000000000000000L;
            String showName = (str2 == null || str2.isEmpty()) ? str : str2;
            /*
             * 「（临时会话）」后缀：
             *   - 真实临时会话需要它，便于用户区分来源；
             *   - 邮箱卡片是模块自己的功能入口，不该带这个后缀，
             *     否则显示成「QQ邮箱（临时会话）」很怪。
             * 由调用方通过 isModuleCardName() 决定。
             */
            if (!showName.contains(TEMP_CHAT_TAG) && !isModuleCardName(showName)) {
                showName = showName + TEMP_CHAT_TAG;
            }

            setFieldQuiet(info, "peerUid", str);
            setLongQuiet(info, "peerUin", uin);
            setLongQuiet(info, "contactId", contactId);
            setFieldQuiet(info, "peerName", showName);

            /*
             * chatType：优先沿用模板的，其次用调用方传入的，最后兜底 1（好友）。
             * 宿主按 chatType 分组渲染，强行统一成 1 会让多个临时会话挤成一串。
             */
            int chatType = intOf(fieldValue(obj, "chatType"));
            if (chatType <= 0) chatType = i;
            if (chatType <= 0) chatType = 1;
            setIntQuiet(info, "chatType", chatType);

            int sessionType = intOf(fieldValue(obj, "sessionType"));
            if (sessionType <= 0) sessionType = chatType;
            setIntQuiet(info, "sessionType", sessionType);

            /* msgTime 宿主按秒存，msgId 用毫秒保证唯一 */
            setLongQuiet(info, "msgTime", j2 / 1000);
            setLongQuiet(info, "msgId", j2);

            /*
             * 未读三字段必须齐全（类型不同，写错会被 catch 吞掉等于没写）：
             *   unreadCnt     long  主数字
             *   unreadChatCnt int   会话内条数
             *   unreadFlag    long  是否有未读
             */
            int unread = tempChatUnread(str);
            setLongQuiet(info, "unreadCnt", (long) unread);
            setIntQuiet(info, "unreadChatCnt", unread);
            setLongQuiet(info, "unreadFlag", unread > 0 ? 1L : 0L);

            /* ---------- 2. 构造各子对象 ---------- */
            String previewTxt = previewOf(sTempChatKnown.get(str));
            String timeTxt = formatChatTime(j2);

            Object titleObj = titleCls.newInstance();
            setFieldQuiet(titleObj, "a", showName);

            Object sumObj = sumCls.newInstance();
            setFieldQuiet(sumObj, "a", previewTxt);

            Object unreadObj = null;
            if (unreadCls != null) {
                try {
                    unreadObj = unreadCls.newInstance();
                    setIntQuiet(unreadObj, "a", unread);
                    setLongQuiet(unreadObj, "b", unread > 0 ? 1L : 0L);
                } catch (Throwable ignored) {
                    unreadObj = null;
                }
            }

            Object vasObj = null;
            if (vasCls != null) {
                try {
                    vasObj = vasCls.newInstance();
                } catch (Throwable ignored) {
                    vasObj = null;
                }
            }

            /*
             * AvatarInfo —— 宿主读它取头像。
             *
             * MCP 逆向 M2.5 确认字段结构：
             *     public int        a;   showType
             *     public String     b;   path
             *     public Integer    c;   resId
             *     public Integer    d;   rightBottomIconResId
             *     public Drawable   e;   drawable   ← 直接塞 Drawable 即可显示
             *
             * 邮箱卡片的 peerUid 是模块自造字符串，走 showType=1 拉不到网络头像，
             * 因此改为把模块内置的信封图解码成 Drawable 塞进 e 字段。
             */
            Object avatarObj = null;
            if (avatarCls != null) {
                avatarObj = newAvatar(avatarCls, uin);
                if (avatarObj != null && isModuleCardName(showName)) {
                    try {
                        android.graphics.drawable.Drawable icon = moduleCardIcon();
                        if (icon != null) {
                            /*
                             * AvatarInfo 的渲染优先级（MCP 逆向）：
                             *   a=showType, b=path, c=resId, d=rightBottomIconResId, e=drawable
                             *
                             * 只要 e(drawable) 非空，宿主应优先画它。
                             * 但为避免宿主因 showType=1 去走网络加载并覆盖，
                             * 这里同时把 showType 改成 0、path 清空，
                             * 让它只能落到 drawable 分支。
                             */
                            de.robv.android.xposed.XposedHelpers
                                    .setObjectField(avatarObj, "e", icon);
                            try {
                                de.robv.android.xposed.XposedHelpers
                                        .setIntField(avatarObj, "a", 0);
                                de.robv.android.xposed.XposedHelpers
                                        .setObjectField(avatarObj, "b", "");
                            } catch (Throwable ignored) {
                            }
                            if (sMailAvatarLog++ < 10) {
                                com.tencent.qqlitepro.util.Log.i(
                                        "邮箱卡片: 已设置头像 Drawable");
                            }
                        }
                    } catch (Throwable t) {
                        com.tencent.qqlitepro.util.Log.w(
                                "邮箱卡片: 设置内置图标失败 " + t);
                    }
                }
            }

            /* ---------- 3. Unsafe 分配 ChatItem ---------- */
            Object item = allocateUnsafe(itemCls);
            if (item == null) {
                com.tencent.qqlitepro.util.Log.w(TAG + ": Unsafe 不可用，无法构造 ChatItem");
                return null;
            }

            /* ---------- 4. 逐字段填充 ---------- */
            /* a = RecentContactInfo（宿主大量逻辑从这里取数据） */
            if (!setFieldStrict(item, "a", info, TAG)) return null;
            setLongQuiet(item, "b", uin);
            setFieldQuiet(item, "d", str);              /* peerUid */
            setFieldQuiet(item, "f", titleObj);         /* TitleInfo  → e() 标题   */
            setFieldQuiet(item, "g", timeTxt);          /* 时间文本   → r() 时间   */
            setFieldQuiet(item, "h", sumObj);           /* SummaryInfo→ s() 摘要   */
            if (unreadObj != null) setFieldQuiet(item, "i", unreadObj);
            if (avatarObj != null) setFieldQuiet(item, "e", avatarObj);
            if (vasObj != null) setFieldQuiet(item, "j", vasObj);
            setBooleanQuiet(item, "k", isTempChatTop(str));

            /*
             * 集合/容器字段必须初始化：宿主在构造 DeleteItem/SetTopItem 时会调
             * item.hashCode()/equals()，null 容器会直接 NPE。
             */
            initContainers(item, itemCls);

            /*
             * 关于 viewType（v 字段）：**不需要设置**，已用 MCP 逆向确认。
             *
             * 宿主 RecentContactChatItem.d() 的实现是：
             *     public int d() { return 2; }
             * 它是**硬编码常量**，根本不读 v 字段。
             *
             * 而 v 由 ChatsListAdapter.f(pos) 每次取 item 时用 builder.e() 写入，
             * 属于宿主自己的运行时状态，外部不需要（也无法）伪造。
             *
             * 曾经的误区：以为要写 v 才能避开 BlankBuilderFactory 崩溃。
             * 实际根因是「列表 style 不是 0」，与 v 无关 ——
             * 那类页面现在由 ChatCardInjector.isSafeToInject 的 style 闸门挡掉。
             */

            /* ---------- 5. 完整性自检 ---------- */
            String missing = null;
            if (fieldValue(item, "a") == null) missing = "a(RecentContactInfo)";
            else if (fieldValue(item, "f") == null) missing = "f(TitleInfo)";
            else if (fieldValue(item, "h") == null) missing = "h(SummaryInfo)";
            else if (fieldValue(item, "g") == null) missing = "g(时间文本)";
            if (missing != null) {
                com.tencent.qqlitepro.util.Log.w(TAG + ": 构造结果不完整，缺少 " + missing + "，放弃");
                return null;
            }

            /*
             * 日志降噪：这条在会话列表每次刷新时都会走一遍，
             * 单日刷了 265 次（同一条模块卡）。只在头几次和逢 200 次打印。
             */
            sBuildCardDbg++;
            if (sBuildCardDbg <= 3 || sBuildCardDbg % 200 == 0) {
                com.tencent.qqlitepro.util.Log.i(TAG + ": 构造成功 uid=" + str
                        + " uin=" + uin + " name=" + showName
                        + " chatType=" + chatType + " unread=" + unread
                        + " preview=" + (previewTxt.isEmpty() ? "(空)" : previewTxt)
                        + "（第 " + sBuildCardDbg + " 次）");
            }
            return item;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w(TAG + ": 合成会话条目失败 " + chain(t));
            return null;
        }
    }

    /* ==================== buildTempChatInfo 的小工具 ==================== */

    /** 静默设置对象字段（字段不存在/类型不符都不抛） */
    private static void setFieldQuiet(Object target, String name, Object value) {
        if (target == null) return;
        try {
            de.robv.android.xposed.XposedHelpers.setObjectField(target, name, value);
        } catch (Throwable ignored) {
        }
    }

    /** 严格设置对象字段：成功返回 true */
    private static boolean setFieldStrict(Object target, String name, Object value, String tag) {
        if (target == null) return false;
        try {
            de.robv.android.xposed.XposedHelpers.setObjectField(target, name, value);
            return true;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w(tag + ": 必填字段 " + name + " 写入失败 " + t);
            return false;
        }
    }

    private static void setLongQuiet(Object target, String name, long value) {
        if (target == null) return;
        try {
            de.robv.android.xposed.XposedHelpers.setLongField(target, name, value);
        } catch (Throwable ignored) {
        }
    }

    private static void setIntQuiet(Object target, String name, int value) {
        if (target == null) return;
        try {
            de.robv.android.xposed.XposedHelpers.setIntField(target, name, value);
        } catch (Throwable ignored) {
        }
    }

    private static void setBooleanQuiet(Object target, String name, boolean value) {
        if (target == null) return;
        try {
            de.robv.android.xposed.XposedHelpers.setBooleanField(target, name, value);
        } catch (Throwable ignored) {
        }
    }

    /** Unsafe.allocateInstance：绕过构造器分配实例 */
    private static Object allocateUnsafe(Class<?> clazz) {
        try {
            Class<?> unsafeCls = Class.forName("sun.misc.Unsafe");
            java.lang.reflect.Field f = unsafeCls.getDeclaredField("theUnsafe");
            f.setAccessible(true);
            Object unsafe = f.get(null);
            return unsafeCls.getMethod("allocateInstance", Class.class).invoke(unsafe, clazz);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * 默认头像资源 id。
     *
     * 恒返回 null —— 模块的资源 ID 在宿主进程里会被解析到宿主资源表
     * （Xposed 模块的常见坑），所以不能用 R.drawable 方式给宿主控件设图。
     * 头像改由 ChatCardInjector 用 Bitmap 直接 setImageDrawable。
     */
    private static Integer defaultAvatarRes() {
        return null;
    }

    /**
     * 构造 AvatarInfo。
     *
     * ===== 关于邮箱卡片的空白头像 =====
     *
     * AvatarInfo 的语义是 (showType, path, resId, iconResId)：
     *   showType=1 → 按 path 里的 QQ 号去加载网络头像
     *   showType 其它值 → 用 resId/iconResId 指定的本地资源
     *
     * 邮箱卡片的 peerUid 是模块自造的字符串（不是真实 QQ 号），
     * 走 showType=1 必然拉不到图 → 显示空白。实测就是这个现象。
     *
     * 这里改为：uin<=0 时说明不是真实账号，用一个内置图标资源兜底，
     * 至少不会是一片空白。
     */
    /**
     * 读取模块内置的信封图标（assets/mail_card_icon.png）并解码为 Drawable。
     *
     * 为什么走 assets：Xposed 模块的资源 ID 在宿主进程里会被解析到
     * 宿主的资源表，因此不能用 R.drawable.xxx。assets 是纯文件，不受影响。
     */
    /** 供外部（ChatCardInjector）取邮箱卡片图标 */
    public static android.graphics.drawable.Drawable mailCardIconPublic() {
        return moduleCardIcon();
    }

    private static android.graphics.drawable.Drawable moduleCardIcon() {
        try {
            /*
             * 用**内嵌 base64** 而不是 assets / R.drawable。
             *
             * 踩过的两个坑：
             *   1) R.drawable.xxx —— 模块资源 ID 在宿主进程里会解析到宿主资源表
             *   2) Context.getAssets() —— Ctx.get() 是宿主 Context，
             *      createPackageContext 在 LSPosed 注入环境下也不稳定，
             *      实测始终 FileNotFoundException: mail_card_icon.png
             * 内嵌字节数组完全绕开资源体系，任何进程都能解码。
             */
            byte[] png = android.util.Base64.decode(MAIL_ICON_B64,
                    android.util.Base64.DEFAULT);
            android.graphics.Bitmap bm = android.graphics.BitmapFactory
                    .decodeByteArray(png, 0, png.length);
            if (bm == null) {
                return null;
            }
            android.content.Context c = com.tencent.qqlitepro.util.Ctx.get();
            if (c == null) {
                return new android.graphics.drawable.BitmapDrawable(bm);
            }
            return new android.graphics.drawable.BitmapDrawable(c.getResources(), bm);
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("邮箱卡片: 解码内置图标失败 " + t);
            return null;
        }
    }


    private static Object newAvatar(Class<?> avatarCls, long uin) {
        String path = String.valueOf(uin);
        if (uin <= 0) {
            /*
             * 非真实账号：优先用宿主自带的默认头像资源。
             * 拿不到就退回 showType=1 + 空 path（宿主会画占位图形）。
             */
            Integer fallbackRes = defaultAvatarRes();
            if (fallbackRes != null) {
                try {
                    return avatarCls.getConstructor(Integer.TYPE, String.class,
                                    Integer.class, Integer.class)
                            .newInstance(Integer.valueOf(0), "", fallbackRes, fallbackRes);
                } catch (Throwable ignored) {
                }
            }
        }
        try {
            return avatarCls.getConstructor(Integer.TYPE, String.class,
                            Integer.class, Integer.class)
                    .newInstance(Integer.valueOf(1), path, null, null);
        } catch (Throwable ignored) {
        }
        try {
            return avatarCls.getConstructor(Integer.TYPE, String.class,
                            Integer.class, Integer.class, Integer.TYPE)
                    .newInstance(Integer.valueOf(1), path, null, null, Integer.valueOf(0));
        } catch (Throwable ignored) {
        }
        try {
            return avatarCls.getDeclaredConstructor().newInstance();
        } catch (Throwable ignored) {
        }
        return null;
    }

    /**
     * 初始化 item 上所有「集合 / 容器」类型字段。
     *
     * 用反射遍历字段，遇到 null 且类型是常见容器就补一个空实例。
     * 比逐个硬编码字段名更能适配宿主版本变化。
     */
    private static void initContainers(Object item, Class<?> itemCls) {
        for (Class<?> c = itemCls; c != null && c != java.lang.Object.class; c = c.getSuperclass()) {
            for (java.lang.reflect.Field fld : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(fld.getModifiers())) continue;
                if (fld.getType().isPrimitive()) continue;
                try {
                    fld.setAccessible(true);
                    if (fld.get(item) != null) continue;   // 已有值，不覆盖
                    Class<?> ft = fld.getType();
                    Object empty = null;
                    if (ft == java.util.ArrayList.class || ft == java.util.List.class) {
                        empty = new java.util.ArrayList();
                    } else if (ft == java.util.HashSet.class || ft == java.util.Set.class) {
                        empty = new java.util.HashSet();
                    } else if (ft == java.util.HashMap.class || ft == java.util.Map.class) {
                        empty = new java.util.HashMap();
                    } else if (ft == android.os.Bundle.class) {
                        empty = new android.os.Bundle();
                    }
                    if (empty != null) fld.set(item, empty);
                } catch (Throwable ignored) {
                }
            }
        }
        /* 兜底：硬编码几个已知字段（反射可能因 final/权限失败） */
        setFieldQuiet(item, "n", new java.util.ArrayList());
        setFieldQuiet(item, "o", new java.util.ArrayList());
        setFieldQuiet(item, "u", new java.util.ArrayList());
        setFieldQuiet(item, "A", new java.util.HashSet());
        setFieldQuiet(item, "B", new java.util.ArrayList());
        setFieldQuiet(item, "y", new java.util.HashMap());
        setFieldQuiet(item, "z", new android.os.Bundle());
    }

    /*
     * 曾用于查询「列表样式」以写入 item.v，现已移除。
     *
     * 原因（MCP 逆向 M2.5 确认）：RecentContactChatItem.d() 是
     *     public int d() { return 2; }
     * 硬编码常量，不读 v；v 由宿主 f(pos) 自己用 builder.e() 写入。
     * 所以既不需要、也不应该由我们伪造。
     * 崩溃的真正根因是「列表 style 非 0」，已由
     * ChatCardInjector.isSafeToInject 的 style 闸门处理。
     */

    /**
     * 接收外部传入的 RecentContactInfo 作为会话模板。
     *
     * 供 ChatCardInjector 在收到会话列表时调用 —— 列表里真实 item 的
     * a 字段就是 RecentContactInfo，字段最完整、最可靠。
     *
     * 背景：原先只有 rememberTempChatTemplate(list) 一条捕获路径，
     * 实测从未命中（日志始终「会话模板尚未捕获」），导致邮箱卡片
     * 与临时会话卡片永远构造失败。改为从列表 item 直接提炼。
     */
    /** 这些是模块自建卡片的名字，不加「（临时会话）」后缀 */
    private static boolean isModuleCardName(String n) {
        if (n == null) return false;
        return n.startsWith("QQ邮箱") || n.startsWith("QQ 邮箱")
                || n.startsWith("临时会话汇总");
    }

    public static void adoptTemplateFromListItem(java.lang.Object info) {
        if (info == null) {
            return;
        }
        try {
            if (!info.getClass().getName().endsWith("nativeinterface.RecentContactInfo")) {
                return;
            }
            boolean first = sTempChatTemplate == null;
            sTempChatTemplate = info;
            if (first) {
                com.tencent.qqlitepro.util.Log.i(
                        "临时会话: 已从列表 item 采用会话模板（chatType="
                                + intOf(fieldValue(info, "chatType")) + "）");
            }
        } catch (Throwable ignored) {
        }
    }

    private static void copyFields(java.lang.Object obj, java.lang.Object obj2) {
        if (obj == null || obj2 == null) {
            return;   // 模板还没准备好时不做拷贝，字段由调用方逐个填充
        }
        for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
            for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                if (!java.lang.reflect.Modifier.isStatic(field.getModifiers())) {
                    try {
                        field.setAccessible(true);
                        java.lang.Object v = field.get(obj);
                        /*
                         * 修复"昵称偶发统一变成同一个好友名/卡片互相串内容"：
                         * 浅拷贝会让多个渲染副本共享同一个 List/Map 字段，
                         * 之后对任一副本改名都会波及全部副本。
                         * 对集合/字符串列表做一层复制，切断共享。
                         */
                        if (v instanceof java.util.List) {
                            v = new java.util.ArrayList((java.util.List) v);
                        } else if (v instanceof java.util.Map) {
                            v = new java.util.HashMap((java.util.Map) v);
                        }
                        field.set(obj2, v);
                    } catch (java.lang.Throwable unused) {
                    }
                }
            }
        }
    }

    private static boolean isRecentContactInfo(java.lang.Object obj) {
        return obj != null && obj.getClass().getName().endsWith("nativeinterface.RecentContactInfo");
    }

    private static long digitsOf(java.lang.String str) {
        if (str == null) {
            return 0L;
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt >= '0' && cCharAt <= '9') {
                sb.append(cCharAt);
            } else if (sb.length() > 0) {
                break;
            }
        }
        if (sb.length() == 0) {
            return 0L;
        }
        try {
            return java.lang.Long.parseLong(sb.toString());
        } catch (java.lang.Throwable unused) {
            return 0L;
        }
    }

    private static java.lang.String fetchTempChatNick(int i, java.lang.String str) {
        try {
            java.lang.Object objKernelMsgService = kernelMsgService();
            if (objKernelMsgService == null) {
                return "";
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IGetTempChatInfoCallback");
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda28(strArr, countDownLatch));
            java.lang.reflect.Method method = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelMsgService").getMethod("getTempChatInfo", java.lang.Integer.TYPE, java.lang.String.class, cls);
            method.setAccessible(true);
            method.invoke(objKernelMsgService, java.lang.Integer.valueOf(i), str, objNewProxyInstance);
            countDownLatch.await(2L, java.util.concurrent.TimeUnit.SECONDS);
            java.lang.String str2 = strArr[0];
            if (str2 != null && !str2.isEmpty()) {
                com.tencent.qqlitepro.util.Log.i("临时会话: getTempChatInfo 昵称=" + str2);
            }
            return str2 == null ? "" : str2;
        } catch (java.lang.Throwable unused) {
            return "";
        }
    }

    static /* synthetic */ java.lang.Object lambda$fetchTempChatNick$21(java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        java.lang.Object obj2;
        if ("onResult".equals(method.getName()) && objArr != null && objArr.length >= 2 && (obj2 = objArr[1]) != null) {
            strArr[0] = strOf(fieldValue(obj2, "fromNick"));
        }
        countDownLatch.countDown();
        return null;
    }

    public static java.util.ArrayList<java.lang.Object> getSessions() {
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        sDebug = "";
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            if (methodFindMethod == null) {
                sDebug = "KernelServiceUtil.g() 未找到";
                com.tencent.qqlitepro.util.Log.i("KernelServiceUtil.g() 未找到");
                return arrayList;
            }
            java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
            if (objInvoke == null) {
                sDebug = "IQQNTWrapperSession 为 null，内核尚未就绪";
                com.tencent.qqlitepro.util.Log.i("IQQNTWrapperSession 为 null，内核尚未就绪");
                return arrayList;
            }
            com.tencent.qqlitepro.util.Log.i("getSessions: session=" + objInvoke.getClass().getName());
            java.lang.reflect.Method method = cls("com.tencent.qqnt.kernel.nativeinterface.IQQNTWrapperSession").getMethod("getRecentContactService", new java.lang.Class[0]);
            method.setAccessible(true);
            java.lang.Object objInvoke2 = method.invoke(objInvoke, new java.lang.Object[0]);
            if (objInvoke2 == null) {
                sDebug = "getRecentContactService() 返回 null";
                com.tencent.qqlitepro.util.Log.i("getRecentContactService() 返回 null");
                return arrayList;
            }
            com.tencent.qqlitepro.util.Log.i("getSessions: rcs=" + objInvoke2.getClass().getName());
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelRecentContactService");
            java.util.ArrayList<java.lang.Object> sessionsViaGetInfos = getSessionsViaGetInfos(objInvoke2, cls);
            if (!sessionsViaGetInfos.isEmpty()) {
                return sessionsViaGetInfos;
            }
            java.lang.reflect.Method method2 = cls.getMethod("getRecentContactListSync", new java.lang.Class[0]);
            method2.setAccessible(true);
            java.lang.Object objInvoke3 = method2.invoke(objInvoke2, new java.lang.Object[0]);
            if (objInvoke3 != null) {
                java.lang.String str = "sync sortedContactList count=" + extractSessions(fieldValue(objInvoke3, "sortedContactList"), arrayList) + "\ninfo=" + safeToString(objInvoke3);
                sDebug = str;
                com.tencent.qqlitepro.util.Log.i(str);
                if (!arrayList.isEmpty()) {
                    return arrayList;
                }
            }
            java.util.ArrayList<java.lang.Object> sessionsViaSnapshot = getSessionsViaSnapshot(objInvoke2, cls);
            return !sessionsViaSnapshot.isEmpty() ? sessionsViaSnapshot : arrayList;
        } catch (java.lang.Throwable thRethrow6) {
            java.lang.String str2 = "获取会话列表失败: " + thRethrow6;
            sDebug = str2;
            com.tencent.qqlitepro.util.Log.w(str2);
        }
        return arrayList;
    }

    private static java.util.ArrayList<java.lang.Object> getSessionsViaGetInfos(java.lang.Object obj, java.lang.Class<?> cls) {
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        try {
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelRecentGetContactCallback");
            java.lang.Object[] objArr = new java.lang.Object[1];
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls2.getClassLoader(), new java.lang.Class[]{cls2}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda20(objArr, countDownLatch));
            java.lang.reflect.Method method = cls.getMethod("getRecentContactInfos", cls2);
            method.setAccessible(true);
            method.invoke(obj, objNewProxyInstance);
            if (!countDownLatch.await(5000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                sDebug = "getRecentContactInfos 回调超时";
                com.tencent.qqlitepro.util.Log.i("getRecentContactInfos 回调超时");
                return arrayList;
            }
            java.lang.String str = "getRecentContactInfos count=" + extractSessions(objArr[0], arrayList);
            sDebug = str;
            com.tencent.qqlitepro.util.Log.i(str);
            return arrayList;
        } catch (java.lang.Throwable thRethrow6) {
            java.lang.String str2 = "getRecentContactInfos 失败: " + thRethrow6;
            sDebug = str2;
            com.tencent.qqlitepro.util.Log.w(str2);
        }
        return arrayList;
    }

    static /* synthetic */ java.lang.Object lambda$getSessionsViaGetInfos$22(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    private static java.util.ArrayList<java.lang.Object> getSessionsViaSnapshot(java.lang.Object obj, java.lang.Class<?> cls) {
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        try {
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelRecentSnapShotCallback");
            cls("com.tencent.qqnt.kernel.nativeinterface.CompleteRecentContactInfo");
            java.lang.Object[] objArr = new java.lang.Object[1];
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls2.getClassLoader(), new java.lang.Class[]{cls2}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda17(objArr, countDownLatch));
            java.lang.reflect.Method method = cls.getMethod("getRecentContactListSnapShot", java.lang.Integer.TYPE, cls2);
            method.setAccessible(true);
            method.invoke(obj, 0, objNewProxyInstance);
            if (!countDownLatch.await(5000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                sDebug = "snapshot 回调超时";
                com.tencent.qqlitepro.util.Log.i("snapshot 回调超时");
                return arrayList;
            }
            java.lang.Object obj2 = objArr[0];
            if (obj2 == null) {
                sDebug = "snapshot 返回 null";
                return arrayList;
            }
            java.lang.String str = "snapshot sortedContactList count=" + extractSessions(fieldValue(obj2, "sortedContactList"), arrayList);
            sDebug = str;
            com.tencent.qqlitepro.util.Log.i(str);
            return arrayList;
        } catch (java.lang.Throwable thRethrow6) {
            java.lang.String str2 = "snapshot 获取失败: " + thRethrow6;
            sDebug = str2;
            com.tencent.qqlitepro.util.Log.w(str2);
        }
        return arrayList;
    }

    static /* synthetic */ java.lang.Object lambda$getSessionsViaSnapshot$23(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    public static java.util.ArrayList<java.lang.Object> getBuddies() {
        java.util.ArrayList<java.lang.Object> arrayList = new java.util.ArrayList<>();
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.i("getBuddies: KernelServiceUtil.g() 未找到");
                return arrayList;
            }
            java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
            if (objInvoke == null) {
                com.tencent.qqlitepro.util.Log.i("getBuddies: IQQNTWrapperSession 为 null");
                return arrayList;
            }
            java.lang.reflect.Method method = cls("com.tencent.qqnt.kernel.nativeinterface.IQQNTWrapperSession").getMethod("getBuddyService", new java.lang.Class[0]);
            method.setAccessible(true);
            java.lang.Object objInvoke2 = method.invoke(objInvoke, new java.lang.Object[0]);
            if (objInvoke2 == null) {
                com.tencent.qqlitepro.util.Log.i("getBuddies: getBuddyService() 返回 null");
                return arrayList;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelBuddyService");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.BuddyListReqType");
            java.lang.Enum enumValueOf = java.lang.Enum.valueOf(cls2.asSubclass(java.lang.Enum.class), "KNOMAL");
            java.util.ArrayList arrayList2 = new java.util.ArrayList();
            try {
                java.lang.Class<?> cls3 = cls("com.tencent.qqnt.kernel.nativeinterface.IBuddyListCallback");
                java.lang.Object[] objArr = new java.lang.Object[1];
                java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
                java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls3.getClassLoader(), new java.lang.Class[]{cls3}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda25(objArr, countDownLatch));
                java.lang.reflect.Method method2 = cls.getMethod("getBuddyListV2", java.lang.Boolean.TYPE, cls2, cls3);
                method2.setAccessible(true);
                method2.invoke(objInvoke2, false, enumValueOf, objNewProxyInstance);
                if (countDownLatch.await(6000L, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    java.lang.Object obj = objArr[0];
                    if (obj instanceof java.util.List) {
                        extractBuddies(obj, arrayList2);
                    }
                }
            } catch (java.lang.Throwable thRethrow6) {
                com.tencent.qqlitepro.util.Log.w("getBuddies: getBuddyListV2 失败: " + thRethrow6);
            }
            if (arrayList2.isEmpty()) {
                try {
                    java.lang.reflect.Method method3 = cls.getMethod("getBuddyListFromCache", cls2);
                    method3.setAccessible(true);
                    java.lang.Object objInvoke3 = method3.invoke(objInvoke2, enumValueOf);
                    if (objInvoke3 instanceof java.util.List) {
                        extractBuddies(objInvoke3, arrayList2);
                    }
                } catch (java.lang.Throwable th2) {
                    com.tencent.qqlitepro.util.Log.w("getBuddies: getBuddyListFromCache 失败: " + th2);
                }
            }
            arrayList.addAll(arrayList2);
            com.tencent.qqlitepro.util.Log.i("getBuddies: 好友 " + arrayList.size() + " 个");
        } catch (java.lang.Throwable th3) {
            com.tencent.qqlitepro.util.Log.w("获取好友列表失败: " + th3);
        }
        return arrayList;
    }

    static /* synthetic */ java.lang.Object lambda$getBuddies$24(java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr2) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr2 == null || objArr2.length < 3) {
            return null;
        }
        objArr[0] = objArr2[2];
        countDownLatch.countDown();
        return null;
    }

    /* JADX WARN: Code duplicated, block: B:40:0x009e  */
    private static void extractBuddies(java.lang.Object obj, java.util.ArrayList<java.lang.Object> arrayList) {
        java.lang.String strValueOf;
        if (obj instanceof java.util.List) {
            java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap();
            for (java.lang.Object obj2 : arrayList) {
                if (obj2 instanceof java.util.Map) {
                    java.lang.String str = str(((java.util.Map) obj2).get("peerUid"));
                    if (!str.isEmpty()) {
                        linkedHashMap.put(str, obj2);
                    }
                }
            }
            for (java.lang.Object obj3 : (java.util.List) obj) {
                if (obj3 != null) {
                    java.lang.Object objFieldValue = fieldValue(obj3, "buddyList");
                    if (objFieldValue instanceof java.util.List) {
                        for (java.lang.Object obj4 : (java.util.List) objFieldValue) {
                            if (obj4 != null) {
                                java.lang.Object objFieldValue2 = fieldValue(obj4, "coreInfo");
                                if (objFieldValue2 == null) {
                                    objFieldValue2 = obj4;
                                }
                                java.lang.String str2 = str(fieldValue(objFieldValue2, "uid"));
                                if (!str2.isEmpty()) {
                                    java.lang.Object objFieldValue3 = fieldValue(objFieldValue2, "uin");
                                    if (objFieldValue3 instanceof java.lang.Number) {
                                        java.lang.Number number = (java.lang.Number) objFieldValue3;
                                        if (number.longValue() > 0) {
                                            strValueOf = java.lang.String.valueOf(number.longValue());
                                        } else {
                                            strValueOf = "";
                                        }
                                    } else {
                                        strValueOf = "";
                                    }
                                    java.lang.String str3 = str(fieldValue(objFieldValue2, "nick"));
                                    java.lang.String str4 = str(fieldValue(objFieldValue2, "remark"));
                                    java.util.LinkedHashMap linkedHashMap2 = new java.util.LinkedHashMap();
                                    linkedHashMap2.put("chatType", 1);
                                    linkedHashMap2.put("peerUid", str2);
                                    linkedHashMap2.put("peerUin", strValueOf);
                                    linkedHashMap2.put("peerName", str3);
                                    linkedHashMap2.put("remark", str4);
                                    linkedHashMap2.put("avatarPath", str(fieldValue(obj4, "avatarPath")));
                                    linkedHashMap2.put("typeName", "好友");
                                    java.lang.Object obj5 = linkedHashMap.get(str2);
                                    if (obj5 instanceof java.util.Map) {
                                        java.util.Map map = (java.util.Map) obj5;
                                        java.lang.Object obj6 = map.get("peerUin");
                                        if (obj6 == null || java.lang.String.valueOf(obj6).isEmpty()) {
                                            map.put("peerUin", strValueOf);
                                        }
                                        java.lang.Object obj7 = map.get("remark");
                                        if (obj7 == null || java.lang.String.valueOf(obj7).isEmpty()) {
                                            map.put("remark", str4);
                                        }
                                    } else {
                                        linkedHashMap.put(str2, linkedHashMap2);
                                        arrayList.add(linkedHashMap2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private static int extractSessions(java.lang.Object obj, java.util.ArrayList<java.lang.Object> arrayList) {
        if (obj instanceof java.util.List) {
            java.util.Iterator it = ((java.util.List) obj).iterator();
            while (it.hasNext()) {
                arrayList.add(sessionToMap(it.next()));
            }
            return arrayList.size();
        }
        if (obj == null || !obj.getClass().isArray()) {
            return 0;
        }
        int length = java.lang.reflect.Array.getLength(obj);
        for (int i = 0; i < length; i++) {
            arrayList.add(sessionToMap(java.lang.reflect.Array.get(obj, i)));
        }
        return arrayList.size();
    }

    public static java.lang.Boolean queryOfficialGroupState(long j) {
        /* 快路：本进程已确认过（推送命中 / 门禁通过）直接放行，不再走内核 */
        if (sOfficialGroupSeen.get()) {
            return java.lang.Boolean.TRUE;
        }
        /*
         * 快路 2：历史曾经确认过（未过期）。
         * 这是「重启好几次才识别」的正面解法 ——
         * 只要成功识别过一次就落盘，之后重启直接放行，不必再赌内核缓存时机。
         */
        if (sCachedOfficialGroupAt > 0
                && java.lang.System.currentTimeMillis() - sCachedOfficialGroupAt
                   < OFFICIAL_GROUP_CACHE_TTL_MS) {
            com.tencent.qqlitepro.util.Log.i("官方群校验: 命中本地已确认记录，直接放行");
            sOfficialGroupSeen.set(true);
            return java.lang.Boolean.TRUE;
        }
        long jCurrentTimeMillis = java.lang.System.currentTimeMillis() + java.lang.Math.max(0L, j);
        int round = 0;
        while (true) {
            round++;
            if (kernelSessionReady()) {
                /*
                 * 每轮重新走一遍：群列表 → 会话 → 群资料。
                 * 顺序按「代价从低到高」排，但任何一步拿到确凿证据立即返回。
                 */
                java.lang.Boolean boolInGroupViaGroupList = inGroupViaGroupList(OFFICIAL_GROUP_CODE, GROUP_LIST_TIMEOUT_MS);
                if (java.lang.Boolean.TRUE.equals(boolInGroupViaGroupList)) {
                    com.tencent.qqlitepro.util.Log.i("官方群校验: 内核群列表命中 群号=801524531");
                    markOfficialGroupConfirmed();
                    return java.lang.Boolean.TRUE;
                }
                if (java.lang.Boolean.FALSE.equals(boolInGroupViaGroupList)) {
                    /*
                     * 群列表（已 forceFetch 全量）明确没有该群。
                     * 仍继续交叉验证：会话列表 + 群资料。
                     * 任一命中即视为已加入；全部仍无线索才判 FALSE。
                     */
                    com.tencent.qqlitepro.util.Log.i("官方群校验: 群列表未命中，转交叉验证（第 " + round + " 轮）");
                    try {
                        java.util.ArrayList<java.lang.Object> sessions = getSessions();
                        if (!sessions.isEmpty() && containsGroupSession(sessions, OFFICIAL_GROUP_CODE)) {
                            com.tencent.qqlitepro.util.Log.i("官方群校验: 会话列表命中官方群，判定为已加入");
                            markOfficialGroupConfirmed();
                            return java.lang.Boolean.TRUE;
                        }
                    } catch (java.lang.Throwable ignored) {
                    }
                    java.lang.Boolean direct = queryGroupInfoExists(OFFICIAL_GROUP_CODE, 8000L);
                    if (java.lang.Boolean.TRUE.equals(direct)) {
                        markOfficialGroupConfirmed();
                        return java.lang.Boolean.TRUE;
                    }
                    /*
                     * 只有「会话列表能用 且 明确不含官方群」才敢判未加入。
                     * 群资料查询无结果一律视为「无法确认」，
                     * 因为冷启动/弱网时内核同样返回空。
                     */
                    try {
                        java.util.ArrayList<java.lang.Object> sessions = getSessions();
                        if (!sessions.isEmpty()) {
                            com.tencent.qqlitepro.util.Log.i("官方群校验: 群列表与会话均未命中且会话列表可用，判定为未加入");
                            return java.lang.Boolean.FALSE;
                        }
                        com.tencent.qqlitepro.util.Log.i("官方群校验: 会话列表为空，无法确认");
                    } catch (java.lang.Throwable ignored) {
                    }
                    return null;
                }
                try {
                    java.util.ArrayList<java.lang.Object> sessions = getSessions();
                    if (!sessions.isEmpty()) {
                        boolean zContainsGroupSession = containsGroupSession(sessions, OFFICIAL_GROUP_CODE);
                        com.tencent.qqlitepro.util.Log.i("官方群校验: 群列表不可用，会话数=" + sessions.size() + " 群号=" + OFFICIAL_GROUP_CODE + " 会话命中=" + zContainsGroupSession);
                        if (zContainsGroupSession) {
                            markOfficialGroupConfirmed();
                            return java.lang.Boolean.TRUE;
                        }
                        com.tencent.qqlitepro.util.Log.i("官方群校验: 会话列表可用但未命中，不下结论（等内核群列表）");
                    }
                } catch (java.lang.Throwable thRethrow6) {
                    com.tencent.qqlitepro.util.Log.w("官方群校验会话扫描异常: " + thRethrow6);
                }
                /* 群列表拿不到时，用群资料兜底一次 */
                java.lang.Boolean direct2 = queryGroupInfoExists(OFFICIAL_GROUP_CODE, 8000L);
                if (java.lang.Boolean.TRUE.equals(direct2)) {
                    markOfficialGroupConfirmed();
                    return java.lang.Boolean.TRUE;
                }
            }
            if (java.lang.System.currentTimeMillis() >= jCurrentTimeMillis) {
                com.tencent.qqlitepro.util.Log.i("官方群校验: 内核数据未就绪，本轮无法判定（不等同于未加入）");
                return null;
            }
            try {
                java.lang.Thread.sleep(Math.min(600L, 200L * round));
            } catch (java.lang.InterruptedException unused) {
                com.tencent.qqlitepro.util.Log.w("官方群校验被中断，本轮无法判定");
                return null;
            }
        }
    }

    /** 确认已加入官方群：记忆 + 落盘，之后重启即可直接放行 */
    private static void markOfficialGroupConfirmed() {
        sOfficialGroupSeen.set(true);
        if (java.lang.System.currentTimeMillis() - sCachedOfficialGroupAt < 60000L) {
            return;
        }
        persistOfficialGroupConfirmed();
    }

    /** 官方群确认记录的 Context（宿主 Application，缓存复用） */
    private static volatile android.content.Context sGateCtx = null;

    /**
     * 取一个能读 SharedPreferences 的 Context。
     *
     * MsgCache.appContext() 在很早期是 null（门禁就在这个阶段执行），
     * 所以这里缓存第一个拿到的宿主 Context，之后一直复用。
     */
    private static android.content.Context gateCtx() {
        android.content.Context c = sGateCtx;
        if (c != null) {
            return c;
        }
        try {
            c = com.tencent.qqlitepro.cache.MsgCache.appContext();
        } catch (java.lang.Throwable ignored) {
        }
        if (c == null) {
            try {
                c = com.tencent.qqlitepro.util.Ctx.get();
            } catch (java.lang.Throwable ignored) {
            }
        }
        if (c != null) {
            sGateCtx = c;
        }
        return c;
    }

    /** 启动时把落盘的确认记录读回内存 */
    public static void loadOfficialGroupCache() {
        if (readGatePref()) {
            return;
        }
        /* Context 还没就绪：后台持续重试（门禁可能在极早期就被调用） */
        new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 60; i++) {
                    try {
                        java.lang.Thread.sleep(300L);
                    } catch (java.lang.InterruptedException ie) {
                        return;
                    }
                    if (readGatePref()) {
                        return;
                    }
                }
            }
        }, "qqmax-gate-load").start();
    }

    private static boolean readGatePref() {
        try {
            android.content.Context ctx = gateCtx();
            if (ctx == null) {
                return false;
            }
            long at = ctx.getSharedPreferences(OFFICIAL_GROUP_PREF, 0)
                    .getLong(OFFICIAL_GROUP_PREF_KEY, 0L);
            if (at <= 0) {
                com.tencent.qqlitepro.util.Log.i("官方群校验: 无历史确认记录");
                return true;
            }
            sCachedOfficialGroupAt = at;
            long ageSec = (java.lang.System.currentTimeMillis() - at) / 1000L;
            com.tencent.qqlitepro.util.Log.i("官方群校验: 读取到历史确认记录 age=" + ageSec + "s");
            /*
             * 记录有效期内直接放行：这是「重启后才识别不了」的正面解法。
             * 只要成功识别过一次，之后重启都不必再赌内核缓存时机。
             */
            if (java.lang.System.currentTimeMillis() - at < OFFICIAL_GROUP_CACHE_TTL_MS) {
                sOfficialGroupSeen.set(true);
                com.tencent.qqlitepro.util.Log.i("官方群校验: 历史记录仍在有效期内，直接放行（跳过内核查询）");
            }
            return true;
        } catch (java.lang.Throwable t) {
            com.tencent.qqlitepro.util.Log.w("官方群校验: 读取确认记录异常 " + t);
            return false;
        }
    }

    /**
     * 落盘「已确认加入官方群」。Context 未就绪时后台重试。
     */
    public static void persistOfficialGroupConfirmed() {
        final long now = java.lang.System.currentTimeMillis();
        sCachedOfficialGroupAt = now;
        if (writeGatePref(now)) {
            return;
        }
        new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 60; i++) {
                    try {
                        java.lang.Thread.sleep(500L);
                    } catch (java.lang.InterruptedException ie) {
                        return;
                    }
                    if (writeGatePref(now)) {
                        return;
                    }
                }
                com.tencent.qqlitepro.util.Log.w("官方群校验: 确认记录落盘失败（Context 一直未就绪）");
            }
        }, "qqmax-gate-persist").start();
    }

    private static boolean writeGatePref(long at) {
        try {
            android.content.Context ctx = gateCtx();
            if (ctx == null) {
                return false;
            }
            ctx.getSharedPreferences(OFFICIAL_GROUP_PREF, 0).edit()
                    .putLong(OFFICIAL_GROUP_PREF_KEY, at).apply();
            com.tencent.qqlitepro.util.Log.i("官方群校验: 已落盘确认记录（有效期 30 天）");
            return true;
        } catch (java.lang.Throwable t) {
            return false;
        }
    }

    /** 用户主动点「刷新」时清掉缓存，强制重新检测 */
    public static void clearOfficialGroupCache() {
        sOfficialGroupSeen.set(false);
        sCachedOfficialGroupAt = 0L;
        try {
            android.content.Context ctx = gateCtx();
            if (ctx != null) {
                ctx.getSharedPreferences(OFFICIAL_GROUP_PREF, 0).edit()
                        .remove(OFFICIAL_GROUP_PREF_KEY).apply();
            }
        } catch (java.lang.Throwable ignored) {
        }
    }

    public static boolean hasOfficialGroupSession(long j) {
        return java.lang.Boolean.TRUE.equals(queryOfficialGroupState(j));
    }

    /**
     * 注册「内核推送里看到官方群」的回调。
     *
     * 用于解决「加群后要重启好几次才识别」：
     * 用户刚扫码进群时，内核会通过 {@code onGroupListUpdate} 把新群推给监听者；
     * 这里注册的回调一旦被触发，MainHook 就能立刻放行注入，完全不用重启宿主。
     */
    public static void setOfficialGroupFoundCallback(java.lang.Runnable r) {
        sOfficialGroupFoundCb = r;
    }

    /** 内核推送里命中了官方群 → 通知一次（幂等） */
    private static void onOfficialGroupSeenByKernel() {
        if (!sOfficialGroupSeen.compareAndSet(false, true)) {
            return;
        }
        com.tencent.qqlitepro.util.Log.i("官方群校验: 内核推送列表命中官方群，立即放行");
        java.lang.Runnable r = sOfficialGroupFoundCb;
        if (r == null) {
            return;
        }
        try {
            new java.lang.Thread(r, "qqmax-gate-kernel-hit").start();
        } catch (java.lang.Throwable t) {
            com.tencent.qqlitepro.util.Log.w("官方群推送回调执行失败: " + t);
        }
    }

    /** 打开一次群列表推送通道（让 onGroupListUpdate 尽早到达） */
    public static void primeGroupListPush() {
        try {
            java.lang.Object svc = kernelGroupService();
            if (svc == null) {
                return;
            }
            ensureGroupNotifyListener(svc);
            java.lang.reflect.Method m = findMethod(svc.getClass(), "getGroupList",
                    java.lang.Boolean.TYPE,
                    cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
            if (m == null) {
                return;
            }
            m.setAccessible(true);
            /*
             * 第一个参数是 forceFetch：传 true 强制向服务端拉一次全量群列表，
             * 这样新加入的群才会被及时推送下来。
             */
            m.invoke(svc, true, loggingOperateCallback(
                    cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"),
                    "primeGroupList"));
        } catch (java.lang.Throwable t) {
            com.tencent.qqlitepro.util.Log.w("官方群校验: 预热群列表失败 " + chain(t));
        }
    }

    /**
     * 延迟预热：宿主 Application.onCreate 之前调 {@code getGroupList} 会抛
     * NPE（MobileQQ.waitAppRuntime() 为 null），所以放到后台线程里轮询等服务就绪。
     */
    public static void primeGroupListPushAsync() {
        new java.lang.Thread(new java.lang.Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 40; i++) {
                    try {
                        java.lang.Thread.sleep(500L);
                    } catch (java.lang.InterruptedException ie) {
                        return;
                    }
                    if (sOfficialGroupSeen.get()) {
                        return;
                    }
                    try {
                        if (kernelGroupService() == null) {
                            continue;
                        }
                        primeGroupListPush();
                        return;
                    } catch (java.lang.Throwable ignored) {
                        /* 运行时还没起来，继续等 */
                    }
                }
            }
        }, "qqmax-prime-group-list").start();
    }

    /**
     * 直接向内核查询某个群是否存在（用于门禁兜底校验）。
     *
     * 不硬编码具体方法名：内核不同版本叫 getGroupInfo / getSimpleGroupInfo / getGroupExtInfo，
     * 这里按"参数含 long 群号 + 回调"且返回 void 的特征动态匹配。
     * 返回 TRUE=在群、FALSE=明确不在群、null=无法确认。
     */
    private static java.lang.Boolean queryGroupInfoExists(long groupCode, long timeoutMs) {
        try {
            java.lang.Object svc = kernelGroupService();
            if (svc == null) {
                return null;
            }
            java.lang.Class<?> cbCls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            if (cbCls == null) {
                return null;
            }
            java.lang.reflect.Method target = null;
            for (java.lang.reflect.Method m : svc.getClass().getMethods()) {
                java.lang.String n = m.getName();
                if (!n.toLowerCase(java.util.Locale.ROOT).contains("groupinfo")) {
                    continue;
                }
                java.lang.Class<?>[] ps = m.getParameterTypes();
                if (ps.length < 2) {
                    continue;
                }
                boolean hasLong = false;
                boolean hasCb = false;
                for (java.lang.Class<?> pc : ps) {
                    if (pc == java.lang.Long.TYPE) {
                        hasLong = true;
                    }
                    if (pc.isAssignableFrom(cbCls) || cbCls.isAssignableFrom(pc)) {
                        hasCb = true;
                    }
                }
                if (hasLong && hasCb) {
                    target = m;
                    break;
                }
            }
            if (target == null) {
                com.tencent.qqlitepro.util.Log.i("官方群校验: 内核无可用群资料查询方法");
                return null;
            }
            target.setAccessible(true);
            final java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(1);
            /* result[0]=结果对象，result[1]=状态码 */
            final java.lang.Object[] result = new java.lang.Object[2];
            java.lang.Object cb = java.lang.reflect.Proxy.newProxyInstance(
                    cbCls.getClassLoader(), new java.lang.Class<?>[]{cbCls},
                    new java.lang.reflect.InvocationHandler() {
                        @Override
                        public java.lang.Object invoke(java.lang.Object proxy, java.lang.reflect.Method m, java.lang.Object[] args) {
                            if ("onResult".equals(m.getName()) && args != null && args.length >= 2) {
                                // args[0]=code(0 成功) args[1]=结果对象
                                result[1] = args[0];
                                result[0] = args[1];
                            }
                            latch.countDown();
                            return null;
                        }
                    });
            // 组装参数：long 群号、回调，其余填默认值
            java.lang.Class<?>[] ps = target.getParameterTypes();
            java.lang.Object[] argv = new java.lang.Object[ps.length];
            boolean longFilled = false;
            for (int i = 0; i < ps.length; i++) {
                if (ps[i] == java.lang.Long.TYPE && !longFilled) {
                    argv[i] = java.lang.Long.valueOf(groupCode);
                    longFilled = true;
                } else if (ps[i].isAssignableFrom(cbCls) || cbCls.isAssignableFrom(ps[i])) {
                    argv[i] = cb;
                } else if (ps[i] == java.lang.Integer.TYPE) {
                    argv[i] = java.lang.Integer.valueOf(0);
                } else if (ps[i] == java.lang.Boolean.TYPE) {
                    argv[i] = java.lang.Boolean.FALSE;
                } else {
                    argv[i] = null;
                }
            }
            target.invoke(svc, argv);
            if (!latch.await(timeoutMs, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                com.tencent.qqlitepro.util.Log.i("官方群校验: 群资料查询超时");
                return null;
            }
            java.lang.Object info = result[0];
            int code = intOf(result[1]);
            if (info == null) {
                /*
                 * 关键修复：以前这里直接返回 FALSE，把「查不到资料」当成「不在群」。
                 * 但内核在冷启动、弱网、限流时同样会返回空 —— 这样就会误判，
                 * 用户明明在群里却被门禁拦下（表现为「要重启好几次才识别」）。
                 * 现在改为返回 null（无法确认），由外层继续用其它渠道交叉验证。
                 */
                com.tencent.qqlitepro.util.Log.i("官方群校验: 群资料无结果 code=" + code + "，不下结论");
                return null;
            }
            /*
             * 拿到 GroupAllInfo 也要看「我的入群时间」：
             * cmdUinJoinTime > 0 才是确凿的在群证据；
             * 为 0 时只说明拿到了群基础资料，不能断定已加入。
             */
            long joinTime = longOf(fieldValue(info, "cmdUinJoinTime"));
            long memberNum = longOf(fieldValue(info, "memberNum"));
            if (joinTime > 0) {
                com.tencent.qqlitepro.util.Log.i("官方群校验: 群资料查询命中（入群时间=" + joinTime + "），判定为已加入");
                return java.lang.Boolean.TRUE;
            }
            com.tencent.qqlitepro.util.Log.i("官方群校验: 群资料已取到但无入群时间（成员数="
                    + memberNum + "），不下结论");
            return null;
        } catch (java.lang.Throwable th) {
            com.tencent.qqlitepro.util.Log.w("官方群校验: 群资料查询异常 " + chain(th));
            return null;
        }
    }

    private static java.lang.Boolean inGroupViaGroupList(long j, long j2) {
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null || ensureGroupNotifyListener(objKernelGroupService) == null) {
                return null;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            java.lang.reflect.Method methodFindMethod = findMethod(objKernelGroupService.getClass(), "getGroupList", java.lang.Boolean.TYPE, cls);
            if (methodFindMethod == null) {
                return null;
            }
            methodFindMethod.setAccessible(true);
            /*
             * 优先走「已到达的推送」：
             * 内核会在群列表变化时主动 onGroupListUpdate 推给监听者，
             * 拿到过的列表直接复用，不必每次主动查询（主动查询在冷启动时经常超时）。
             */
            java.util.List cached = sLastGroupList;
            if (cached != null && !cached.isEmpty()) {
                boolean hitCached = containsGroupCode(cached, j);
                if (hitCached) {
                    com.tencent.qqlitepro.util.Log.i("官方群校验: 复用内核推送的群列表命中（群数=" + cached.size() + "）");
                    return java.lang.Boolean.TRUE;
                }
            }
            com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter = new com.tencent.qqlitepro.http.QqKernel.ApplyWaiter();
            sGroupListWaiter = applyWaiter;
            try {
                /*
                 * 关键修复：第一个参数是 forceFetch（见 IKernelGroupService.getGroupList 签名）。
                 * 旧代码传 false = 只读内核本地缓存，刚启动时缓存往往是空的或只含部分群，
                 * 于是「群列表未命中」→ 误判为未加入 → 用户要重启好几次才能识别。
                 * 现在传 true 强制向服务端拉一次全量群列表。
                 */
                methodFindMethod.invoke(objKernelGroupService, true, loggingOperateCallback(cls, "getGroupList"));
                if (!applyWaiter.latch.await(j2, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                    com.tencent.qqlitepro.util.Log.i("官方群校验: getGroupList 回调超时（" + j2 + "ms），改用推送缓存");
                    /* 超时也检查一次推送缓存：期间可能刚好推过来 */
                    java.util.List late = sLastGroupList;
                    if (late != null && !late.isEmpty() && containsGroupCode(late, j)) {
                        return java.lang.Boolean.TRUE;
                    }
                    return null;
                }
                java.lang.Object obj = applyWaiter.groupList;
                if (!(obj instanceof java.util.List)) {
                    return null;
                }
                java.util.List list = (java.util.List) obj;
                if (list.isEmpty()) {
                    // 空列表不能作为「不在群」的证据
                    return null;
                }
                java.lang.String updateType = applyWaiter.groupListUpdateType;
                com.tencent.qqlitepro.util.Log.i("官方群校验: 群列表已加载，群数=" + list.size()
                        + " 更新类型=" + (updateType == null || updateType.isEmpty() ? "未知" : updateType));
                if (containsGroupCode(list, j)) {
                    return java.lang.Boolean.TRUE;
                }
                /* 全量结果也存进推送缓存，供后续快速复用 */
                sLastGroupList = list;
                /*
                 * 未命中时只有「全量」列表才有判定权。
                 * MODIFIED / REMOVE 推的是变更子集，未命中毫无意义，
                 * 当成「不在群」就是误判的第二个来源。
                 */
                if (updateType != null
                        && (updateType.endsWith("MODIFIED") || updateType.endsWith("REMOVE"))) {
                    com.tencent.qqlitepro.util.Log.i("官方群校验: 群列表是增量推送（" + updateType
                            + "），未命中不代表不在群，不下结论");
                    return null;
                }
                return java.lang.Boolean.valueOf(false);
            } finally {
                sGroupListWaiter = null;
            }
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("官方群校验: getGroupList 路径不可用 " + chain(thRethrow6));
            return null;
        }
    }

    private static boolean containsGroupCode(java.lang.Object obj, long j) {
        if (!(obj instanceof java.util.List)) {
            return false;
        }
        for (java.lang.Object obj2 : (java.util.List) obj) {
            if (!(obj2 instanceof java.lang.Number)) {
                java.lang.Object objFieldValue = fieldValue(obj2, "groupCode");
                if ((objFieldValue instanceof java.lang.Number) && ((java.lang.Number) objFieldValue).longValue() == j) {
                    return true;
                }
            } else if (((java.lang.Number) obj2).longValue() == j) {
                return true;
            }
        }
        return false;
    }

    private static boolean containsGroupSession(java.util.ArrayList<java.lang.Object> arrayList, long j) {
        java.lang.String strValueOf = java.lang.String.valueOf(j);
        for (java.lang.Object obj : arrayList) {
            if (obj instanceof java.util.Map) {
                java.util.Map map = (java.util.Map) obj;
                java.lang.String strValueOf2 = java.lang.String.valueOf(map.get("peerUid"));
                java.lang.String strValueOf3 = java.lang.String.valueOf(map.get("peerUin"));
                if (strValueOf.equals(strValueOf2) || strValueOf.equals(strValueOf3)) {
                    java.lang.Object obj2 = map.get("chatType");
                    if (obj2 == null || intOf(obj2) == 2) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean kernelSessionReady() {
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
            return (methodFindMethod == null || methodFindMethod.invoke(null, new java.lang.Object[0]) == null) ? false : true;
        } catch (java.lang.Throwable unused) {
            return false;
        }
    }

    private static java.lang.Object sessionToMap(java.lang.Object obj) {
        java.util.LinkedHashMap linkedHashMap = new java.util.LinkedHashMap();
        linkedHashMap.put("chatType", fieldValue(obj, "chatType"));
        linkedHashMap.put("peerUid", str(fieldValue(obj, "peerUid")));
        linkedHashMap.put("peerUin", fieldValue(obj, "peerUin"));
        linkedHashMap.put("peerName", str(fieldValue(obj, "peerName")));
        linkedHashMap.put("remark", str(fieldValue(obj, "remark")));
        linkedHashMap.put("memberName", str(fieldValue(obj, "memberName")));
        linkedHashMap.put("avatarPath", resolveAvatarLocalPath(obj));
        linkedHashMap.put("unreadCnt", fieldValue(obj, "unreadCnt"));
        linkedHashMap.put("lastMsgTime", fieldValue(obj, "msgTime"));
        linkedHashMap.put("lastMsg", summarizeLastMsg(fieldValue(obj, "abstractContent")));
        linkedHashMap.put("typeName", chatTypeName(intOf(fieldValue(obj, "chatType"))));
        linkedHashMap.put("rawJson", sessionToRaw(obj));
        return linkedHashMap;
    }

    private static java.lang.String resolveAvatarLocalPath(java.lang.Object obj) {
        java.lang.String str = str(fieldValue(obj, "avatarPath"));
        if (str != null && !str.trim().isEmpty()) {
            return str;
        }
        try {
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                    if (field.getType() == java.lang.String.class) {
                        field.setAccessible(true);
                        java.lang.Object obj2 = field.get(obj);
                        if (obj2 instanceof java.lang.String) {
                            java.lang.String strTrim = ((java.lang.String) obj2).trim();
                            if (!strTrim.isEmpty() && !strTrim.startsWith("http") && (strTrim.startsWith("/") || strTrim.startsWith("file:"))) {
                                return strTrim;
                            }
                        } else {
                            continue;
                        }
                    }
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        java.lang.String str2 = str(fieldValue(obj, "avatarUrl"));
        if (str2 != null && (str2.startsWith("http://") || str2.startsWith("https://"))) {
            return str2;
        }
        try {
            if (intOf(fieldValue(obj, "chatType")) != 2) {
                return null;
            }
            java.lang.String str3 = str(fieldValue(obj, "peerUin"));
            if (str3 == null || str3.isEmpty()) {
                str3 = str(fieldValue(obj, "uin"));
            }
            if (str3 == null || !str3.matches("\\d+")) {
                return null;
            }
            return "https://p.qlogo.cn/gh/" + str3 + "/" + str3 + "/0";
        } catch (java.lang.Throwable unused2) {
            return null;
        }
    }

    private static java.lang.String sessionToRaw(java.lang.Object obj) {
        if (obj == null) {
            return null;
        }
        try {
            com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
            java.util.HashSet hashSet = new java.util.HashSet();
            for (java.lang.Class<?> superclass = obj.getClass(); superclass != null && superclass != java.lang.Object.class; superclass = superclass.getSuperclass()) {
                for (java.lang.reflect.Field field : superclass.getDeclaredFields()) {
                    java.lang.String name = field.getName();
                    if (name != null && !hashSet.contains(name) && !name.startsWith("$") && !name.contains("this$")) {
                        hashSet.add(name);
                        try {
                            field.setAccessible(true);
                            addRawField(jsonObject, name, field.get(obj));
                        } catch (java.lang.Throwable unused) {
                        }
                    }
                }
            }
            return new com.google.gson.Gson().toJson((com.google.gson.JsonElement) jsonObject);
        } catch (java.lang.Throwable thRethrow6) {
            com.tencent.qqlitepro.util.Log.w("会话原始JSON编排失败: " + thRethrow6);
            return null;
        }
    }

    private static void addRawField(com.google.gson.JsonObject jsonObject, java.lang.String str, java.lang.Object obj) {
        try {
            if (obj == null) {
                jsonObject.addProperty(str, (java.lang.String) null);
                return;
            }
            if (!(obj instanceof java.lang.String) && !(obj instanceof java.lang.Character)) {
                if (!(obj instanceof java.lang.Long) && !(obj instanceof java.lang.Integer) && !(obj instanceof java.lang.Short) && !(obj instanceof java.lang.Byte)) {
                    if (!(obj instanceof java.lang.Double) && !(obj instanceof java.lang.Float)) {
                        if (obj instanceof java.lang.Boolean) {
                            jsonObject.addProperty(str, (java.lang.Boolean) obj);
                            return;
                        }
                        if (obj instanceof java.lang.Number) {
                            jsonObject.addProperty(str, java.lang.Double.valueOf(((java.lang.Number) obj).doubleValue()));
                            return;
                        }
                        if (obj.getClass().isEnum()) {
                            jsonObject.addProperty(str, java.lang.String.valueOf(obj));
                            return;
                        }
                        if (obj.getClass().isArray() && obj.getClass().getComponentType().isPrimitive()) {
                            java.lang.StringBuilder sb = new java.lang.StringBuilder();
                            sb.append('[');
                            int length = java.lang.reflect.Array.getLength(obj);
                            for (int i = 0; i < length; i++) {
                                if (i > 0) {
                                    sb.append(',');
                                }
                                sb.append(java.lang.reflect.Array.get(obj, i));
                            }
                            sb.append(']');
                            jsonObject.addProperty(str, sb.toString());
                            return;
                        }
                        java.lang.String strValueOf = java.lang.String.valueOf(obj);
                        if (strValueOf.length() > 400) {
                            strValueOf = strValueOf.substring(0, 400) + "...";
                        }
                        jsonObject.addProperty(str, strValueOf);
                        return;
                    }
                    jsonObject.addProperty(str, java.lang.Double.valueOf(((java.lang.Number) obj).doubleValue()));
                    return;
                }
                jsonObject.addProperty(str, java.lang.Long.valueOf(((java.lang.Number) obj).longValue()));
                return;
            }
            jsonObject.addProperty(str, java.lang.String.valueOf(obj));
        } catch (java.lang.Throwable unused) {
        }
    }

    private static java.lang.String summarizeLastMsg(java.lang.Object obj) {
        java.lang.String strElementToText;
        if (!(obj instanceof java.util.List)) {
            return null;
        }
        java.lang.StringBuilder sb = new java.lang.StringBuilder();
        for (java.lang.Object obj2 : (java.util.List) obj) {
            if (obj2 != null && (strElementToText = elementToText(obj2)) != null && !strElementToText.isEmpty()) {
                if (sb.length() > 0) {
                    sb.append(' ');
                }
                if (sb.length() + strElementToText.length() > 80) {
                    break;
                }
                sb.append(strElementToText);
            }
        }
        if (sb.length() == 0) {
            return null;
        }
        return sb.toString();
    }

    private static java.lang.String elementToText(java.lang.Object obj) {
        java.lang.String str;
        java.lang.Integer numIntObj = intObj(fieldValue(obj, "elementType"));
        if (numIntObj == null) {
            return "";
        }
        int iIntValue = numIntObj.intValue();
        if (iIntValue == 1) {
            return "[图片]";
        }
        if (iIntValue == 2) {
            java.lang.Object objFieldValue = fieldValue(obj, "textElement");
            return (objFieldValue == null || (str = str(fieldValue(objFieldValue, "content"))) == null || str.isEmpty()) ? "[文本]" : str;
        }
        if (iIntValue == 3) {
            return "[语音]";
        }
        if (iIntValue != 4) {
            return iIntValue != 6 ? "[消息]" : "[表情]";
        }
        return "[视频]";
    }

    private static java.lang.String chatTypeName(int i) {
        if (i == 1) {
            return "好友";
        }
        if (i == 2) {
            return "群聊";
        }
        if (i == 3) {
            return "临时会话";
        }
        if (i == 4) {
            return "频道(子区)";
        }
        return "类型" + i;
    }

    private static java.lang.Integer intObj(java.lang.Object obj) {
        if (obj instanceof java.lang.Number) {
            return java.lang.Integer.valueOf(((java.lang.Number) obj).intValue());
        }
        return null;
    }

    private static java.lang.String safeToString(java.lang.Object obj) {
        if (obj == null) {
            return "null";
        }
        try {
            java.lang.String strValueOf = java.lang.String.valueOf(obj);
            if (strValueOf.length() <= 600) {
                return strValueOf;
            }
            return strValueOf.substring(0, 600) + "...";
        } catch (java.lang.Throwable thRethrow6) {
            return "toString threw " + thRethrow6;
        }
    }

    private static java.lang.String str(java.lang.Object obj) {
        if (obj == null) {
            return null;
        }
        return java.lang.String.valueOf(obj);
    }

    private static void patchForwardSelectLimit(java.lang.ClassLoader classLoader) {
        int i;
        if (classLoader == null) {
            return;
        }
        try {
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(java.lang.Class.forName("com.tencent.qqnt.watch.fs.FriendSelectFragment", false, classLoader), "onCreate", new java.lang.Object[]{android.os.Bundle.class, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass16()});
            try {
                com.tencent.qqlitepro.util.Log.i("[转发限制] FriendSelectFragment.r(maxSize) 上限已去除");
                i = 1;
            } catch (java.lang.Throwable thRethrow6) {
                i = 1;
                com.tencent.qqlitepro.util.Log.w("[转发限制] FriendSelectFragment hook 失败: " + thRethrow6);
            }
        } catch (java.lang.Throwable th2) {
            java.lang.Throwable thRethrow7 = th2;
            i = 0;
        }
        try {
            de.robv.android.xposed.XposedHelpers.findAndHookMethod(java.lang.Class.forName("com.tencent.qqnt.watch.fs.GroupMemberSelectFragment", false, classLoader), "onCreate", new java.lang.Object[]{android.os.Bundle.class, new com.tencent.qqlitepro.http.QqKernel.AnonymousClass17()});
            i++;
            com.tencent.qqlitepro.util.Log.i("[转发限制] GroupMemberSelectFragment.k(maxSize) 上限已去除");
        } catch (java.lang.Throwable th3) {
            com.tencent.qqlitepro.util.Log.w("[转发限制] GroupMemberSelectFragment hook 失败: " + th3);
        }
        if (i > 0) {
            com.tencent.qqlitepro.util.Log.i("[转发限制] 转发会话选择数量上限已去除（hook " + i + " 个 Fragment）");
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$16, reason: invalid class name */
    static class AnonymousClass16 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass16() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                de.robv.android.xposed.XposedHelpers.setIntField(methodHookParam.thisObject, "r", Integer.MAX_VALUE);
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    /* JADX INFO: renamed from: com.tencent.qqlitepro.http.QqKernel$17, reason: invalid class name */
    static class AnonymousClass17 extends de.robv.android.xposed.XC_MethodHook {
        AnonymousClass17() {
        }

        protected void afterHookedMethod(de.robv.android.xposed.XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                de.robv.android.xposed.XposedHelpers.setIntField(methodHookParam.thisObject, "k", Integer.MAX_VALUE);
            } catch (java.lang.Throwable unused) {
            }
        }
    }

    private static java.lang.Object kernelBuddyService() throws java.lang.Throwable {
        java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "g", new java.lang.Class[0]);
        if (methodFindMethod == null) {
            throw new java.lang.NoSuchMethodException("KernelServiceUtil.g()(IQQNTWrapperSession) not found");
        }
        java.lang.Object objInvoke = methodFindMethod.invoke(null, new java.lang.Object[0]);
        if (objInvoke == null) {
            throw new java.lang.IllegalStateException("IQQNTWrapperSession 为 null（内核未就绪）");
        }
        java.lang.reflect.Method methodFindMethod2 = findMethod(objInvoke.getClass(), "getBuddyService", new java.lang.Class[0]);
        if (methodFindMethod2 == null) {
            throw new java.lang.NoSuchMethodException("IQQNTWrapperSession.getBuddyService() not found");
        }
        java.lang.Object objInvoke2 = methodFindMethod2.invoke(objInvoke, new java.lang.Object[0]);
        if (objInvoke2 != null) {
            return objInvoke2;
        }
        throw new java.lang.IllegalStateException("IKernelBuddyService 为 null（内核未就绪）");
    }

    private static long parseLongOr0(java.lang.String str) {
        if (str == null) {
            return 0L;
        }
        try {
            return java.lang.Long.parseLong(str.trim());
        } catch (java.lang.Throwable unused) {
            return 0L;
        }
    }

    private static boolean boolOf(java.lang.Object obj) {
        if (obj instanceof java.lang.Boolean) {
            return ((java.lang.Boolean) obj).booleanValue();
        }
        return obj != null && java.lang.Boolean.parseBoolean(java.lang.String.valueOf(obj));
    }

    private static java.lang.String enumName(java.lang.Object obj) {
        return obj instanceof java.lang.Enum ? ((java.lang.Enum) obj).name() : "";
    }

    private static int enumOrdinal(java.lang.Object obj) {
        if (obj instanceof java.lang.Enum) {
            return ((java.lang.Enum) obj).ordinal();
        }
        return -1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    static final class ApplyWaiter {
        volatile java.lang.Object buddyReqInfo;
        volatile java.lang.Object buddySetting;
        volatile java.lang.Object groupList;
        volatile long groupNextSeq;
        volatile java.lang.Object groupNotifies;
        /*
         * onGroupListUpdate 的 updateType。
         * GETALL / REFRESHALL 才是「全量列表」，此时未命中才能判为不在群；
         * MODIFIED / REMOVE 只带变更子集，绝不能当全量判断（否则误判未加入）。
         */
        volatile java.lang.String groupListUpdateType;
        final java.util.concurrent.CountDownLatch latch;



        private ApplyWaiter() {
            this.latch = new java.util.concurrent.CountDownLatch(1);
        }
    }

    private static java.lang.Object defaultReturnValue(java.lang.Class<?> cls) {
        if (cls == java.lang.Boolean.TYPE) {
            return java.lang.Boolean.FALSE;
        }
        if (cls == java.lang.Long.TYPE) {
            return 0L;
        }
        if (cls == java.lang.Integer.TYPE) {
            return 0;
        }
        if (cls == java.lang.Short.TYPE) {
            return (short) 0;
        }
        if (cls == java.lang.Byte.TYPE) {
            return (byte) 0;
        }
        if (cls == java.lang.Character.TYPE) {
            return (char) 0;
        }
        if (cls == java.lang.Float.TYPE) {
            return java.lang.Float.valueOf(0.0f);
        }
        if (cls == java.lang.Double.TYPE) {
            return java.lang.Double.valueOf(0.0d);
        }
        return null;
    }

    private static java.lang.Object applyListener() {
        java.lang.Object obj = sApplyListener;
        if (obj != null) {
            return obj;
        }
        synchronized (com.tencent.qqlitepro.http.QqKernel.class) {
            if (sApplyListener != null) {
                return sApplyListener;
            }
            try {
                java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IKernelBuddyListener");
                java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls, cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupListener")}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda19());
                sApplyListener = objNewProxyInstance;
                return objNewProxyInstance;
            } catch (java.lang.Throwable thRethrow7) {
                com.tencent.qqlitepro.util.Log.w("申请: 监听创建失败 " + chain(thRethrow7));
                return null;
            }
        }
    }

    static /* synthetic */ java.lang.Object lambda$applyListener$25(java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter;
        try {
            java.lang.String name = method.getName();
            if ("onBuddyReqChange".equals(name) && objArr != null && objArr.length >= 1) {
                com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter2 = sBuddyReqWaiter;
                if (applyWaiter2 != null) {
                    applyWaiter2.buddyReqInfo = objArr[0];
                    applyWaiter2.latch.countDown();
                }
            } else if ("onCheckBuddySettingResult".equals(name) && objArr != null && objArr.length >= 1) {
                com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter3 = sBuddySettingWaiter;
                if (applyWaiter3 != null) {
                    applyWaiter3.buddySetting = objArr[0];
                    applyWaiter3.latch.countDown();
                }
            } else if ("onGroupSingleScreenNotifies".equals(name) && objArr != null && objArr.length >= 3) {
                com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter4 = sGroupNotifyWaiter;
                if (applyWaiter4 != null) {
                    applyWaiter4.groupNextSeq = longOf(objArr[1]);
                    applyWaiter4.groupNotifies = objArr[2];
                    applyWaiter4.latch.countDown();
                }
            } else if ("onGroupListUpdate".equals(name) && objArr != null && objArr.length >= 2) {
                /*
                 * 实时放行：内核推送的群列表里一旦出现官方群，
                 * 立刻通知门禁通过，用户加群后无需重启宿主。
                 */
                try {
                    if (objArr[1] instanceof java.util.List) {
                        sLastGroupList = (java.util.List) objArr[1];
                        if (containsGroupCode(objArr[1], OFFICIAL_GROUP_CODE)) {
                            onOfficialGroupSeenByKernel();
                        }
                    }
                } catch (java.lang.Throwable ignored) {
                }
                if ((applyWaiter = sGroupListWaiter) != null) {
                    applyWaiter.groupListUpdateType = objArr[0] == null
                            ? "" : java.lang.String.valueOf(objArr[0]);
                    applyWaiter.groupList = objArr[1];
                    applyWaiter.latch.countDown();
                }
            }
        } catch (java.lang.Throwable unused) {
        }
        return defaultReturnValue(method.getReturnType());
    }

    private static java.lang.Object ensureBuddyListener(java.lang.Object obj) {
        if (sBuddyListenerReady) {
            return obj;
        }
        try {
            java.lang.Object objApplyListener = applyListener();
            java.lang.reflect.Method methodFindMethod = findMethod(obj.getClass(), "addKernelBuddyListener", cls("com.tencent.qqnt.kernel.nativeinterface.IKernelBuddyListener"));
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("申请: IKernelBuddyService.addKernelBuddyListener 未找到");
                return null;
            }
            methodFindMethod.setAccessible(true);
            methodFindMethod.invoke(obj, objApplyListener);
            sBuddyListenerReady = true;
            com.tencent.qqlitepro.util.Log.i("申请: 好友监听已注册");
            return obj;
        } catch (java.lang.Throwable thRethrow7) {
            com.tencent.qqlitepro.util.Log.w("申请: 好友监听注册失败 " + chain(thRethrow7));
            return null;
        }
    }

    private static java.lang.Object ensureGroupNotifyListener(java.lang.Object obj) {
        if (sGroupNotifyListenerReady) {
            return obj;
        }
        try {
            java.lang.Object objApplyListener = applyListener();
            java.lang.reflect.Method methodFindMethod = findMethod(obj.getClass(), "addKernelGroupListener", cls("com.tencent.qqnt.kernel.nativeinterface.IKernelGroupListener"));
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("申请: IKernelGroupService.addKernelGroupListener 未找到");
                return null;
            }
            methodFindMethod.setAccessible(true);
            methodFindMethod.invoke(obj, objApplyListener);
            sGroupNotifyListenerReady = true;
            com.tencent.qqlitepro.util.Log.i("申请: 群通知监听已注册");
            return obj;
        } catch (java.lang.Throwable thRethrow7) {
            com.tencent.qqlitepro.util.Log.w("申请: 群通知监听注册失败 " + chain(thRethrow7));
            return null;
        }
    }

    private static java.lang.Object loggingOperateCallback(java.lang.Class<?> cls, java.lang.String str) {
        return java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda5(str));
    }

    static /* synthetic */ java.lang.Object lambda$loggingOperateCallback$26(java.lang.String str, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if ("onResult".equals(method.getName()) && objArr != null) {
            java.lang.StringBuilder sb = new java.lang.StringBuilder();
            sb.append(str);
            sb.append(" onResult code=");
            sb.append(objArr.length > 0 ? objArr[0] : null);
            sb.append(" msg=");
            sb.append(objArr.length > 1 ? objArr[1] : null);
            com.tencent.qqlitepro.util.Log.i(sb.toString());
        }
        return null;
    }

    private static com.tencent.qqlitepro.http.QqKernel.ApplyResult awaitOperate(java.lang.reflect.Method method, java.lang.Object obj, java.lang.Object[] objArr, long j) {
        return awaitOperate(method, obj, objArr, j, false);
    }

    private static com.tencent.qqlitepro.http.QqKernel.ApplyResult awaitOperate(java.lang.reflect.Method method, java.lang.Object obj, java.lang.Object[] objArr, long j, boolean z) {
        com.tencent.qqlitepro.http.QqKernel.ApplyResult applyResult = new com.tencent.qqlitepro.http.QqKernel.ApplyResult();
        try {
            if (method == null) {
                applyResult.msg = "内核方法未找到";
                return applyResult;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            int[] iArr = {-1};
            java.lang.String[] strArr = {""};
            java.util.concurrent.CountDownLatch countDownLatch = new java.util.concurrent.CountDownLatch(1);
            java.lang.Object objNewProxyInstance = java.lang.reflect.Proxy.newProxyInstance(cls.getClassLoader(), new java.lang.Class[]{cls}, new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda21(iArr, strArr, countDownLatch));
            java.lang.Object[] objArr2 = new java.lang.Object[objArr.length + 1];
            java.lang.System.arraycopy(objArr, 0, objArr2, 0, objArr.length);
            objArr2[objArr.length] = objNewProxyInstance;
            method.setAccessible(true);
            if (z && android.os.Looper.myLooper() != android.os.Looper.getMainLooper()) {
                java.util.concurrent.CountDownLatch countDownLatch2 = new java.util.concurrent.CountDownLatch(1);
                new android.os.Handler(android.os.Looper.getMainLooper()).post(new com.tencent.qqlitepro.http.QqKernel$$ExternalSyntheticLambda22(method, obj, objArr2, countDownLatch2));
                countDownLatch2.await(3000L, java.util.concurrent.TimeUnit.MILLISECONDS);
            } else {
                method.invoke(obj, objArr2);
            }
            if (j <= 0) {
                j = 5000;
            }
            if (!countDownLatch.await(j, java.util.concurrent.TimeUnit.MILLISECONDS)) {
                applyResult.timeout = true;
                applyResult.msg = "等待内核 onResult 回调超时";
                return applyResult;
            }
            applyResult.code = iArr[0];
            applyResult.msg = strArr[0];
            return applyResult;
        } catch (java.lang.reflect.InvocationTargetException e) {
            applyResult.msg = "内核调用异常: " + chain(e.getCause());
            return applyResult;
        } catch (java.lang.Throwable thRethrow7) {
            applyResult.msg = "内核调用异常: " + chain(thRethrow7);
            return applyResult;
        }
    }

    static /* synthetic */ java.lang.Object lambda$awaitOperate$27(int[] iArr, java.lang.String[] strArr, java.util.concurrent.CountDownLatch countDownLatch, java.lang.Object obj, java.lang.reflect.Method method, java.lang.Object[] objArr) throws java.lang.Throwable {
        if (!"onResult".equals(method.getName()) || objArr == null) {
            return null;
        }
        if (objArr.length > 0) {
            java.lang.Object obj2 = objArr[0];
            if (obj2 instanceof java.lang.Number) {
                iArr[0] = ((java.lang.Number) obj2).intValue();
            }
        }
        if (objArr.length > 1) {
            strArr[0] = strOf(objArr[1]);
        }
        countDownLatch.countDown();
        return null;
    }

    static /* synthetic */ void lambda$awaitOperate$28(java.lang.reflect.Method method, java.lang.Object obj, java.lang.Object[] objArr, java.util.concurrent.CountDownLatch countDownLatch) {
        try {
            method.invoke(obj, objArr);
        } catch (java.lang.Throwable thRethrow7) {
            try {
                com.tencent.qqlitepro.util.Log.w("内核调用(主线程)异常: " + chain(thRethrow7));
            } finally {
                countDownLatch.countDown();
            }
        }
    }

    public static com.google.gson.JsonObject getFriendRequests(long j) {
        try {
            java.lang.Object objKernelBuddyService = kernelBuddyService();
            if (ensureBuddyListener(objKernelBuddyService) == null) {
                return null;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            java.lang.reflect.Method methodFindMethod = findMethod(objKernelBuddyService.getClass(), "getBuddyReq", cls);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("好友申请: getBuddyReq(IOperateCallback) 未找到");
                return null;
            }
            com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter = new com.tencent.qqlitepro.http.QqKernel.ApplyWaiter();
            sBuddyReqWaiter = applyWaiter;
            try {
                methodFindMethod.setAccessible(true);
                methodFindMethod.invoke(objKernelBuddyService, loggingOperateCallback(cls, "好友申请: getBuddyReq"));
                java.util.concurrent.CountDownLatch countDownLatch = applyWaiter.latch;
                if (j <= 0) {
                    j = 5000;
                }
                countDownLatch.await(j, java.util.concurrent.TimeUnit.MILLISECONDS);
                sBuddyReqWaiter = null;
                if (applyWaiter.buddyReqInfo == null) {
                    com.tencent.qqlitepro.util.Log.w("好友申请: 内核未推送 onBuddyReqChange（超时）");
                    return null;
                }
                com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
                jsonObject.addProperty("unreadNums", java.lang.Integer.valueOf(intOf(fieldValue(applyWaiter.buddyReqInfo, "unreadNums"))));
                com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
                java.lang.Object objFieldValue = fieldValue(applyWaiter.buddyReqInfo, "buddyReqs");
                if (objFieldValue instanceof java.util.Collection) {
                    java.util.Iterator it = ((java.util.Collection) objFieldValue).iterator();
                    while (it.hasNext()) {
                        jsonArray.add(friendReqToJson(it.next()));
                    }
                }
                jsonObject.addProperty("total", java.lang.Integer.valueOf(jsonArray.size()));
                jsonObject.add("requests", jsonArray);
                return jsonObject;
            } catch (java.lang.Throwable thRethrow7) {
                sBuddyReqWaiter = null;
                throw thRethrow7;
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("获取好友申请失败: " + chain(th2));
            return null;
        }
    }

    private static com.google.gson.JsonObject friendReqToJson(java.lang.Object obj) {
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        jsonObject.addProperty("uid", strOf(fieldValue(obj, "friendUid")));
        jsonObject.addProperty("nick", strOf(fieldValue(obj, "friendNick")));
        jsonObject.addProperty("avatarUrl", strOf(fieldValue(obj, "friendAvatarUrl")));
        jsonObject.addProperty("verifyMsg", strOf(fieldValue(obj, "extWords")));
        jsonObject.addProperty("reqTime", java.lang.Long.valueOf(longOf(fieldValue(obj, "reqTime"))));
        int iIntOf = intOf(fieldValue(obj, "reqType"));
        jsonObject.addProperty("reqType", java.lang.Integer.valueOf(iIntOf));
        jsonObject.addProperty("reqTypeName", reqTypeName(iIntOf));
        jsonObject.addProperty("isBuddy", java.lang.Boolean.valueOf(boolOf(fieldValue(obj, "isBuddy"))));
        jsonObject.addProperty("isUnread", java.lang.Boolean.valueOf(boolOf(fieldValue(obj, "isUnread"))));
        jsonObject.addProperty("isDoubt", java.lang.Boolean.valueOf(boolOf(fieldValue(obj, "isDoubt"))));
        jsonObject.addProperty("isAgreed", java.lang.Boolean.valueOf(boolOf(fieldValue(obj, "isAgreed"))));
        jsonObject.addProperty("isInitiator", java.lang.Boolean.valueOf(boolOf(fieldValue(obj, "isInitiator"))));
        java.lang.Object objFieldValue = fieldValue(obj, "groupCode");
        jsonObject.addProperty("groupCode", java.lang.Long.valueOf(objFieldValue == null ? 0L : longOf(objFieldValue)));
        jsonObject.addProperty("sourceId", java.lang.Integer.valueOf(intOf(fieldValue(obj, "sourceId"))));
        jsonObject.addProperty("commFriendNum", java.lang.Integer.valueOf(intOf(fieldValue(obj, "commFriendNum"))));
        return jsonObject;
    }

    private static java.lang.String reqTypeName(int i) {
        try {
            java.lang.Object[] enumConstants = cls("com.tencent.qqnt.kernel.nativeinterface.ReqType").getEnumConstants();
            return (i < 0 || i >= enumConstants.length) ? "" : java.lang.String.valueOf(enumConstants[i]);
        } catch (java.lang.Throwable unused) {
            return "";
        }
    }

    private static java.lang.Object fetchBuddySetting(java.lang.Object obj, long j, java.lang.String str, long j2) {
        try {
            if (ensureBuddyListener(obj) == null) {
                return null;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.ReqBuddySettingType");
            java.lang.Enum enumValueOf = java.lang.Enum.valueOf(cls.asSubclass(java.lang.Enum.class), "KBYUIN");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            java.lang.reflect.Method methodFindMethod = findMethod(obj.getClass(), "getTargetBuddySettingByType", java.lang.Long.TYPE, java.lang.String.class, cls, cls2);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("好友申请: getTargetBuddySettingByType 未找到");
                return null;
            }
            com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter = new com.tencent.qqlitepro.http.QqKernel.ApplyWaiter();
            sBuddySettingWaiter = applyWaiter;
            try {
                methodFindMethod.setAccessible(true);
                java.lang.Object[] objArr = new java.lang.Object[4];
                objArr[0] = java.lang.Long.valueOf(j);
                objArr[1] = str == null ? "" : str;
                objArr[2] = enumValueOf;
                objArr[3] = loggingOperateCallback(cls2, "好友申请: 查设置");
                methodFindMethod.invoke(obj, objArr);
                applyWaiter.latch.await(j2 <= 0 ? 3000L : j2, java.util.concurrent.TimeUnit.MILLISECONDS);
                return applyWaiter.buddySetting;
            } finally {
                sBuddySettingWaiter = null;
            }
        } catch (java.lang.Throwable thRethrow7) {
            com.tencent.qqlitepro.util.Log.w("好友申请: 查询目标好友设置失败 " + chain(thRethrow7));
            return null;
        }
    }

    public static com.tencent.qqlitepro.http.QqKernel.ApplyResult sendFriendRequest(java.lang.String str, java.lang.String str2, java.lang.String str3, int i, java.lang.String str4, java.lang.String str5, int i2, int i3, long j) {
        int iIntOf;
        com.tencent.qqlitepro.http.QqKernel.ApplyResult applyResult = new com.tencent.qqlitepro.http.QqKernel.ApplyResult();
        try {
            java.lang.Object objKernelApiBuddyService = kernelApiBuddyService();
            if (objKernelApiBuddyService == null) {
                objKernelApiBuddyService = kernelBuddyService();
            }
            long longOr0 = parseLongOr0(str);
            java.lang.String strTrim = str2 == null ? "" : str2.trim();
            java.lang.String strTrim2 = str3 == null ? "" : str3.trim();
            if (longOr0 == 0 && strTrim.isEmpty()) {
                applyResult.msg = "缺少参数：uin 或 uid";
                return applyResult;
            }
            if (i < 0) {
                java.lang.Object objFetchBuddySetting = fetchBuddySetting(kernelBuddyService(), longOr0, strTrim, 3000L);
                if (objFetchBuddySetting != null) {
                    iIntOf = intOf(fieldValue(objFetchBuddySetting, "addFriendSetting"));
                    if (strTrim2.isEmpty()) {
                        strTrim2 = strOf(fieldValue(objFetchBuddySetting, "phoneNumber"));
                    }
                } else {
                    iIntOf = 0;
                }
            } else {
                iIntOf = i;
            }
            if (iIntOf == 2) {
                applyResult.msg = "对方已设置拒绝任何人添加（addFriendSetting=2）";
                return applyResult;
            }
            int i4 = i2 > 0 ? i2 : 3001;
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.ReqToFriend");
            java.lang.Class<?> cls2 = cls("com.tencent.qqnt.kernel.nativeinterface.Verify");
            java.lang.Object objNewInstance = cls2.newInstance();
            java.lang.reflect.Constructor<?> constructor = cls.getConstructor(java.lang.Long.TYPE, java.lang.String.class, java.lang.String.class, java.lang.Integer.TYPE, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.String.class, cls2, java.lang.Integer.TYPE, java.lang.Integer.TYPE);
            java.lang.Object[] objArr = new java.lang.Object[11];
            objArr[0] = java.lang.Long.valueOf(longOr0);
            if (longOr0 > 0) {
                strTrim = null;
            }
            objArr[1] = strTrim;
            objArr[2] = strTrim2;
            objArr[3] = java.lang.Integer.valueOf(iIntOf);
            objArr[4] = str4 == null ? "" : str4;
            objArr[5] = str5 == null ? "" : str5;
            objArr[6] = 0;
            objArr[7] = "";
            objArr[8] = objNewInstance;
            objArr[9] = java.lang.Integer.valueOf(i4);
            objArr[10] = java.lang.Integer.valueOf(i3);
            java.lang.Object objNewInstance2 = constructor.newInstance(objArr);
            java.lang.reflect.Method methodFindMethodAny = findMethodAny(objKernelApiBuddyService.getClass(), cls, cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"), "f", "reqToAddFriends");
            java.lang.StringBuilder sb = new java.lang.StringBuilder("好友申请: svc=");
            sb.append(objKernelApiBuddyService.getClass().getName());
            sb.append(" method=");
            sb.append(methodFindMethodAny == null ? "null" : methodFindMethodAny.getName());
            sb.append(" uin=");
            sb.append(longOr0);
            sb.append(" setting=");
            sb.append(iIntOf);
            sb.append(" src=");
            sb.append(i4);
            sb.append(" phone=");
            sb.append(strTrim2.isEmpty() ? "(空)" : "(有)");
            com.tencent.qqlitepro.util.Log.i(sb.toString());
            if (methodFindMethodAny == null) {
                applyResult.msg = "内核要求方法未找到（reqToAddFriends/f）";
                return applyResult;
            }
            return awaitOperate(methodFindMethodAny, objKernelApiBuddyService, new java.lang.Object[]{objNewInstance2}, j, true);
        } catch (java.lang.Throwable thRethrow7) {
            applyResult.msg = "发送好友申请异常: " + chain(thRethrow7);
            return applyResult;
        }
    }

    private static java.lang.Object kernelApiBuddyService() {
        try {
            java.lang.reflect.Method methodFindMethod = findMethod(cls("com.tencent.qqnt.msg.KernelServiceUtil"), "a", new java.lang.Class[0]);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("好友申请: KernelServiceUtil.a() 未找到");
                return null;
            }
            return methodFindMethod.invoke(null, new java.lang.Object[0]);
        } catch (java.lang.Throwable thRethrow7) {
            com.tencent.qqlitepro.util.Log.w("好友申请: 获取 IBuddyService 失败 " + chain(thRethrow7));
            return null;
        }
    }

    private static java.lang.reflect.Method findMethodAny(java.lang.Class<?> cls, java.lang.Class<?> cls2, java.lang.Class<?> cls3, java.lang.String... strArr) {
        java.util.ArrayList<java.lang.reflect.Method> arrayList = new java.util.ArrayList();
        while (cls != null && cls != java.lang.Object.class) {
            for (java.lang.reflect.Method method : cls.getDeclaredMethods()) {
                java.lang.Class<?>[] parameterTypes = method.getParameterTypes();
                if (parameterTypes.length == 2 && parameterTypes[0] == cls2 && parameterTypes[1] == cls3) {
                    arrayList.add(method);
                }
            }
            cls = cls.getSuperclass();
        }
        for (java.lang.String str : strArr) {
            for (java.lang.reflect.Method method2 : arrayList) {
                if (str.equals(method2.getName())) {
                    method2.setAccessible(true);
                    return method2;
                }
            }
        }
        if (arrayList.isEmpty()) {
            return null;
        }
        java.lang.reflect.Method method3 = (java.lang.reflect.Method) arrayList.get(0);
        method3.setAccessible(true);
        return method3;
    }

    public static com.tencent.qqlitepro.http.QqKernel.ApplyResult approveFriendRequest(java.lang.String str, boolean z, java.lang.String str2, long j, long j2) {
        com.tencent.qqlitepro.http.QqKernel.ApplyResult applyResult = new com.tencent.qqlitepro.http.QqKernel.ApplyResult();
        if (str != null) {
            try {
                if (!str.trim().isEmpty()) {
                    java.lang.Object objKernelBuddyService = kernelBuddyService();
                    java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.ApprovalBuddyRequest");
                    java.lang.Object objNewInstance = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "friendUid", str.trim());
                    de.robv.android.xposed.XposedHelpers.setBooleanField(objNewInstance, "accept", z);
                    if (str2 == null) {
                        str2 = "";
                    }
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "refuseMsg", str2);
                    if (j <= 0) {
                        j = java.lang.System.currentTimeMillis();
                    }
                    de.robv.android.xposed.XposedHelpers.setLongField(objNewInstance, "reqTime", j);
                    java.lang.reflect.Method methodFindMethod = findMethod(objKernelBuddyService.getClass(), "approvalFriendRequest", cls, cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
                    if (methodFindMethod == null) {
                        applyResult.msg = "approvalFriendRequest(ApprovalBuddyRequest,IOperateCallback) 未找到";
                        return applyResult;
                    }
                    return awaitOperate(methodFindMethod, objKernelBuddyService, new java.lang.Object[]{objNewInstance}, j2);
                }
            } catch (java.lang.Throwable thRethrow7) {
                java.lang.StringBuilder sb = new java.lang.StringBuilder();
                sb.append(z ? "同意" : "拒绝");
                sb.append("好友申请异常: ");
                sb.append(chain(thRethrow7));
                applyResult.msg = sb.toString();
                return applyResult;
            }
        }
        applyResult.msg = "缺少参数：uid（申请人 uid）";
        return applyResult;
    }

    public static com.google.gson.JsonObject getGroupRequests(boolean z, long j, int i, long j2) {
        try {
            java.lang.Object objKernelGroupService = kernelGroupService();
            if (objKernelGroupService == null) {
                com.tencent.qqlitepro.util.Log.w("群申请: IKernelGroupService 为 null（内核未就绪）");
                return null;
            }
            if (ensureGroupNotifyListener(objKernelGroupService) == null) {
                return null;
            }
            java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback");
            java.lang.reflect.Method methodFindMethod = findMethod(objKernelGroupService.getClass(), "getSingleScreenNotifies", java.lang.Boolean.TYPE, java.lang.Long.TYPE, java.lang.Integer.TYPE, cls);
            if (methodFindMethod == null) {
                com.tencent.qqlitepro.util.Log.w("群申请: getSingleScreenNotifies 未找到");
                return null;
            }
            com.tencent.qqlitepro.http.QqKernel.ApplyWaiter applyWaiter = new com.tencent.qqlitepro.http.QqKernel.ApplyWaiter();
            sGroupNotifyWaiter = applyWaiter;
            try {
                methodFindMethod.setAccessible(true);
                java.lang.Object[] objArr = new java.lang.Object[4];
                objArr[0] = java.lang.Boolean.valueOf(z);
                objArr[1] = java.lang.Long.valueOf(j);
                objArr[2] = java.lang.Integer.valueOf(i <= 0 ? 14 : i);
                objArr[3] = loggingOperateCallback(cls, "群申请: getSingleScreenNotifies");
                methodFindMethod.invoke(objKernelGroupService, objArr);
                applyWaiter.latch.await(j2 <= 0 ? 5000L : j2, java.util.concurrent.TimeUnit.MILLISECONDS);
                sGroupNotifyWaiter = null;
                if (applyWaiter.groupNotifies == null) {
                    com.tencent.qqlitepro.util.Log.w("群申请: 内核未推送 onGroupSingleScreenNotifies（超时）");
                    return null;
                }
                com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
                com.google.gson.JsonArray jsonArray = new com.google.gson.JsonArray();
                if (applyWaiter.groupNotifies instanceof java.util.Collection) {
                    java.util.Iterator it = ((java.util.Collection) applyWaiter.groupNotifies).iterator();
                    while (it.hasNext()) {
                        jsonArray.add(groupNotifyToJson(it.next()));
                    }
                }
                jsonObject.addProperty("nextSeq", java.lang.Long.valueOf(applyWaiter.groupNextSeq));
                jsonObject.addProperty("total", java.lang.Integer.valueOf(jsonArray.size()));
                jsonObject.add("requests", jsonArray);
                return jsonObject;
            } catch (java.lang.Throwable thRethrow7) {
                sGroupNotifyWaiter = null;
                throw thRethrow7;
            }
        } catch (java.lang.Throwable th2) {
            com.tencent.qqlitepro.util.Log.w("获取加群申请失败: " + chain(th2));
            return null;
        }
    }

    private static com.google.gson.JsonObject groupNotifyToJson(java.lang.Object obj) {
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        jsonObject.addProperty("seq", java.lang.Long.valueOf(longOf(fieldValue(obj, "seq"))));
        jsonObject.addProperty("actionTime", java.lang.Long.valueOf(longOf(fieldValue(obj, "actionTime"))));
        jsonObject.addProperty("postscript", strOf(fieldValue(obj, "postscript")));
        jsonObject.addProperty("warningTips", strOf(fieldValue(obj, "warningTips")));
        java.lang.Object objFieldValue = fieldValue(obj, "type");
        jsonObject.addProperty("type", java.lang.Integer.valueOf(enumOrdinal(objFieldValue)));
        jsonObject.addProperty("typeName", enumName(objFieldValue));
        java.lang.Object objFieldValue2 = fieldValue(obj, "status");
        jsonObject.addProperty("status", java.lang.Integer.valueOf(enumOrdinal(objFieldValue2)));
        jsonObject.addProperty("statusName", enumName(objFieldValue2));
        java.lang.Object objFieldValue3 = fieldValue(obj, "group");
        jsonObject.addProperty("groupCode", java.lang.Long.valueOf(objFieldValue3 == null ? 0L : longOf(fieldValue(objFieldValue3, "groupCode"))));
        jsonObject.addProperty("groupName", objFieldValue3 == null ? "" : strOf(fieldValue(objFieldValue3, "groupName")));
        jsonObject.add("applicant", notifyUserToJson(fieldValue(obj, "user1")));
        jsonObject.add("inviter", notifyUserToJson(fieldValue(obj, "user2")));
        jsonObject.add("actionUser", notifyUserToJson(fieldValue(obj, "actionUser")));
        return jsonObject;
    }

    private static com.google.gson.JsonObject notifyUserToJson(java.lang.Object obj) {
        com.google.gson.JsonObject jsonObject = new com.google.gson.JsonObject();
        jsonObject.addProperty("uid", strOf(fieldValue(obj, "uid")));
        jsonObject.addProperty("nick", strOf(fieldValue(obj, "nickName")));
        return jsonObject;
    }

    private static java.lang.Object groupNotifyMsgType(java.lang.String str) throws java.lang.Throwable {
        java.lang.String upperCase = str == null ? "" : str.trim().toUpperCase();
        if (upperCase.isEmpty()) {
            upperCase = "REQUESTJOINNEEDADMINISTRATORPASS";
        }
        return java.lang.Enum.valueOf(cls("com.tencent.qqnt.kernel.nativeinterface.GroupNotifyMsgType").asSubclass(java.lang.Enum.class), upperCase);
    }

    /* JADX WARN: Code duplicated, block: B:33:0x0073  */
    private static java.lang.Object groupNotifyOperateType(java.lang.String str) throws java.lang.Throwable {
        java.lang.String upperCase = str == null ? "" : str.trim().toUpperCase();
        if ("AGREE".equals(upperCase) || "ACCEPT".equals(upperCase) || "TRUE".equals(upperCase) || "1".equals(upperCase)) {
            upperCase = "KAGREE";
        } else if ("REFUSE".equals(upperCase) || "REJECT".equals(upperCase) || "FALSE".equals(upperCase) || "0".equals(upperCase)) {
            upperCase = "KREFUSE";
        } else if ("IGNORE".equals(upperCase)) {
            upperCase = "KIGNORE";
        } else if ("DELETE".equals(upperCase)) {
            upperCase = "KDELETE";
        } else if (!upperCase.startsWith("K")) {
            upperCase = "KAGREE";
        }
        return java.lang.Enum.valueOf(cls("com.tencent.qqnt.kernel.nativeinterface.GroupNotifyOperateType").asSubclass(java.lang.Enum.class), upperCase);
    }

    public static com.tencent.qqlitepro.http.QqKernel.ApplyResult operateGroupRequest(java.lang.String str, long j, java.lang.String str2, java.lang.String str3, java.lang.String str4, long j2) {
        com.tencent.qqlitepro.http.QqKernel.ApplyResult applyResult = new com.tencent.qqlitepro.http.QqKernel.ApplyResult();
        if (str != null) {
            try {
                if (!str.trim().isEmpty()) {
                    long j3 = str.trim().matches("\\d+") ? java.lang.Long.parseLong(str.trim()) : groupCodeOf(str.trim());
                    if (j3 == 0) {
                        applyResult.msg = "无法解析群号 groupCode（groupId=" + str + "）";
                        return applyResult;
                    }
                    java.lang.Object objKernelGroupService = kernelGroupService();
                    if (objKernelGroupService == null) {
                        applyResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                        return applyResult;
                    }
                    java.lang.Object objNewInstance = cls("com.tencent.qqnt.kernel.nativeinterface.GroupNotifyTargetMsg").newInstance();
                    de.robv.android.xposed.XposedHelpers.setLongField(objNewInstance, "seq", j);
                    de.robv.android.xposed.XposedHelpers.setLongField(objNewInstance, "groupCode", j3);
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "type", groupNotifyMsgType(str2));
                    if (str4 == null) {
                        str4 = "";
                    }
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "postscript", str4);
                    java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.GroupNotifyOperateMsg");
                    java.lang.Object objNewInstance2 = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "operateType", groupNotifyOperateType(str3));
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance2, "targetMsg", objNewInstance);
                    java.lang.reflect.Method methodFindMethod = findMethod(objKernelGroupService.getClass(), "operateSysNotify", java.lang.Boolean.TYPE, cls, cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
                    if (methodFindMethod != null) {
                        return awaitOperate(methodFindMethod, objKernelGroupService, new java.lang.Object[]{java.lang.Boolean.FALSE, objNewInstance2}, j2);
                    }
                    applyResult.msg = "operateSysNotify(boolean,GroupNotifyOperateMsg,IOperateCallback) 未找到";
                    return applyResult;
                }
            } catch (java.lang.Throwable thRethrow7) {
                applyResult.msg = "处理加群申请异常: " + chain(thRethrow7);
                return applyResult;
            }
        }
        applyResult.msg = "缺少参数：groupId";
        return applyResult;
    }

    public static com.tencent.qqlitepro.http.QqKernel.ApplyResult sendGroupRequest(java.lang.String str, java.lang.String str2, int i, int i2, long j) {
        com.tencent.qqlitepro.http.QqKernel.ApplyResult applyResult = new com.tencent.qqlitepro.http.QqKernel.ApplyResult();
        if (str != null) {
            try {
                if (!str.trim().isEmpty()) {
                    long j2 = str.trim().matches("\\d+") ? java.lang.Long.parseLong(str.trim()) : groupCodeOf(str.trim());
                    if (j2 == 0) {
                        applyResult.msg = "无法解析群号 groupCode（groupId=" + str + "）";
                        return applyResult;
                    }
                    java.lang.Object objKernelGroupService = kernelGroupService();
                    if (objKernelGroupService == null) {
                        applyResult.msg = "IKernelGroupService 为 null（内核未就绪）";
                        return applyResult;
                    }
                    java.lang.Class<?> cls = cls("com.tencent.qqnt.kernel.nativeinterface.ReqToGroup");
                    java.lang.Object objNewInstance = cls.newInstance();
                    de.robv.android.xposed.XposedHelpers.setLongField(objNewInstance, "groupCode", j2);
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "sourceId", i);
                    de.robv.android.xposed.XposedHelpers.setIntField(objNewInstance, "sourceSubId", i2);
                    if (str2 == null) {
                        str2 = "";
                    }
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "applyMsg", str2);
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "auth", "");
                    de.robv.android.xposed.XposedHelpers.setObjectField(objNewInstance, "token", "");
                    java.lang.reflect.Method methodFindMethod = findMethod(objKernelGroupService.getClass(), "reqToJoinGroup", cls, cls("com.tencent.qqnt.kernel.nativeinterface.IOperateCallback"));
                    if (methodFindMethod == null) {
                        applyResult.msg = "reqToJoinGroup(ReqToGroup,IOperateCallback) 未找到";
                        return applyResult;
                    }
                    return awaitOperate(methodFindMethod, objKernelGroupService, new java.lang.Object[]{objNewInstance}, j);
                }
            } catch (java.lang.Throwable thRethrow7) {
                applyResult.msg = "申请加群异常: " + chain(thRethrow7);
                return applyResult;
            }
        }
        applyResult.msg = "缺少参数：groupId";
        return applyResult;
    }

    /**
     * 构造「QQ 邮箱」会话卡片 item（供主列表置顶显示）。
     *
     * 复用临时会话的 item 构造管线（buildTempChatInfo），
     * 只是把 uid / 昵称 / 预览 / 未读换成邮箱的语义。
     *
     * @param uid     固定占位 uid（qqmax_mail_card），用于识别与剥离
     * @param name    显示名（QQ邮箱）
     * @param preview 预览文案
     * @param unread  未读数
     * @return 宿主可渲染的 RecentContactChatItem；模板未就绪返回 null
     */
    /** 「模板未捕获」日志节流时间戳 */
    private static volatile long sMailNoTemplateLoggedAt = 0L;

    /** 快照诊断计数 */
    private static volatile int sSnapshotDbg = 0;

    /** 邮箱卡片头像日志计数（降噪） */
    private static volatile int sMailAvatarLog = 0;

    /** 模块卡片构造次数（仅用于日志降噪） */
    private static volatile int sBuildCardDbg = 0;

    public static java.lang.Object buildMailCardItem(java.lang.String uid,
                                                     java.lang.String name,
                                                     java.lang.String preview,
                                                     int unread) {
        try {
            java.lang.Object template = sTempChatTemplate;
            if (template == null) {
                /*
                 * 模板尚未捕获时的**快速兜底**（优化重开邮箱功能的注入速度）。
                 *
                 * 旧实现直接 return null 等下一次 submitList —— 但模板只在
                 * 宿主首次渲染会话列表时捕获，用户关掉邮箱功能再打开时，
                 * 列表早已渲染完毕，不会再触发捕获，
                 * 于是卡片要等到下次刷新（甚至重启）才出现。
                 *
                 * buildTempChatInfo 内部用 copyFields 从模板复制字段，
                 * 传入一个空 RecentContactInfo 也能走到「逐字段填充」分支，
                 * 只是少了一些宿主默认值（会被我们的显式赋值覆盖）。
                 * 这样首次 submitList 就能直接出卡片。
                 */
                try {
                    template = cls("com.tencent.qqnt.kernel.nativeinterface"
                            + ".RecentContactInfo").newInstance();
                    com.tencent.qqlitepro.util.Log.i(
                            "邮箱卡片: 模板未就绪，改用空 RecentContactInfo 兜底构造");
                } catch (Throwable t) {
                    long now = java.lang.System.currentTimeMillis();
                    if (now - sMailNoTemplateLoggedAt > 60_000L) {
                        sMailNoTemplateLoggedAt = now;
                        com.tencent.qqlitepro.util.Log.i(
                                "邮箱卡片: 会话模板尚未捕获且无法兜底，本次跳过");
                    }
                    return null;
                }
            }
            /*
             * buildTempChatInfo 会用模板克隆出 RecentContactInfo，
             * 再包成 RecentContactChatItem。
             * 昵称走 str2，msgTime 传当前时间保证排序靠前。
             */
            java.lang.Object item = buildTempChatInfo(template, uid, 0L, 1,
                    name, java.lang.System.currentTimeMillis());
            if (item == null) {
                com.tencent.qqlitepro.util.Log.w(
                        "邮箱卡片: buildTempChatInfo 返回 null（详见上一条构造失败日志）");
                return null;
            }
            /*
             * 覆盖预览与未读。
             *
             * 修正：unreadCnt 是 **long**，原实现用 setIntField 写，
             * 类型不符会抛异常被 catch 吞掉 → 未读数从未真正写入。
             * 这里改 setLongField，并补齐 unreadChatCnt / unreadFlag。
             */
            java.lang.Object info = innerContactInfo(item);
            if (info != null) {
                try {
                    de.robv.android.xposed.XposedHelpers.setObjectField(
                            info, "abstractContent", preview);
                } catch (Throwable ignored) {
                }
                setLongQuiet(info, "unreadCnt", (long) unread);
                setIntQuiet(info, "unreadChatCnt", unread);
                setLongQuiet(info, "unreadFlag", unread > 0 ? 1L : 0L);
            } else {
                com.tencent.qqlitepro.util.Log.w(
                        "邮箱卡片: 取不到内层 RecentContactInfo，预览/未读未覆盖");
            }
            /*
             * ===== 关键：把预览写进 item.h（SummaryInfo）=====
             *
             * 宿主渲染会话列表的摘要读的是 item.h.a（SummaryInfo 的字段 a），
             * 而不是 RecentContactInfo.abstractContent。
             * 只写 abstractContent 会导致卡片副标题空白 —— 实测就是这个现象。
             * 两处都写，保证任何渲染路径都能取到。
             */
            try {
                Object sumObj = de.robv.android.xposed.XposedHelpers
                        .getObjectField(item, "h");
                if (sumObj == null) {
                    ClassLoader cl = item.getClass().getClassLoader();
                    Class<?> sumCls = de.robv.android.xposed.XposedHelpers.findClass(
                            "com.tencent.qqnt.chats.core.adapter.itemdata"
                                    + ".RecentContactChatItem$SummaryInfo", cl);
                    sumObj = sumCls.newInstance();
                    de.robv.android.xposed.XposedHelpers
                            .setObjectField(item, "h", sumObj);
                }
                de.robv.android.xposed.XposedHelpers
                        .setObjectField(sumObj, "a", preview);
            } catch (Throwable t) {
                com.tencent.qqlitepro.util.Log.w("邮箱卡片: 写 SummaryInfo 失败 " + t);
            }
            return item;
        } catch (Throwable t) {
            com.tencent.qqlitepro.util.Log.w("buildMailCardItem 失败 " + t);
            return null;
        }
    }
}
